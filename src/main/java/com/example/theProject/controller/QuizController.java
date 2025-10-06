package com.example.theProject.controller;

import com.example.theProject.entity.*;
import com.example.theProject.repository.*;
import com.example.theProject.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/quiz")
public class QuizController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuizScoreRepository quizScoreRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestRepository testRepository;

    // Home page with scores preview
    @GetMapping("/home")
    public String showHomePage(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            if (user.getRole() == User.UserRole.TEACHER) {
                // Show recent scores for tests created by this teacher in the last 2 hours
                LocalDateTime twoHoursAgo = java.time.LocalDateTime.now().minusHours(2);
                List<com.example.theProject.entity.QuizScore> recentScores = quizScoreRepository.findRecentScoresForTeacher(user.getId(), twoHoursAgo);
                model.addAttribute("recentScores", recentScores);
            } else {
                // Student: show their own recent scores
                List<com.example.theProject.entity.QuizScore> recentScores = quizScoreRepository.findTop5ByUserOrderByAttemptDateDesc(user);
                model.addAttribute("recentScores", recentScores);
            }
            model.addAttribute("userRole", user.getRole());
        }
        return "home";
    }

    // Show random quiz options
    @GetMapping("/random")
    public String showRandomQuizOptions() {
        return "random-quiz";
    }

    // Show assigned test entry
    @GetMapping("/assigned")
    public String showAssignedTestEntry() {
        return "assigned-test";
    }

    // Show test creation form
    @GetMapping("/create-test")
    public String showCreateTestForm() {
        return "create-test";
    }

    // Show teacher's created tests
    @GetMapping("/teacher-tests")
    public String showTeacherTests(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User teacher = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (teacher.getRole() != User.UserRole.TEACHER) {
            return "redirect:/quiz/home";
        }

        List<Test> tests = testRepository.findAll().stream()
                .filter(test -> test.getTeacher().getId().equals(teacher.getId()))
                .toList();

        Map<Long, List<QuizScore>> testScores = new HashMap<>();
        Map<Long, Boolean> hasMoreScores = new HashMap<>();
        for (Test test : tests) {
            List<QuizScore> scores = quizScoreRepository.findByTestIdOrderByAttemptDateDesc(test.getId());
            testScores.put(test.getId(), scores.stream().limit(3).toList());
            hasMoreScores.put(test.getId(), scores.size() > 3);
        }
        model.addAttribute("tests", tests);
        model.addAttribute("testScores", testScores);
        model.addAttribute("hasMoreScores", hasMoreScores);
        return "teacher-tests";
    }

    // Start quiz with selected options
    @GetMapping("/start")
    public String startQuiz(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "difficulty", required = false) String difficulty,
            @RequestParam(value = "amount", required = false) Integer amount,
            @RequestParam(value = "testCode", required = false) String testCode,
            Model model,
            HttpSession session) {

        if (testCode != null) {
            // Handle assigned test
            Test test = testRepository.findByAccessCode(testCode)
                    .orElseThrow(() -> new RuntimeException("Test not found"));
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(test.getStartDateTime()) || now.isAfter(test.getEndDateTime())) {
                model.addAttribute("error", "This test cannot be attempted now. The allowed window is from "
                        + test.getStartDateTime().toString().replace('T', ' ') + " to "
                        + test.getEndDateTime().toString().replace('T', ' ') + ".");
                return "error";
            }
            List<Map<String, Object>> questions = new ArrayList<>();
            for (Question q : test.getQuestions()) {
                Map<String, Object> questionMap = new HashMap<>();
                questionMap.put("question", q.getQuestionText());
                questionMap.put("correct_answer", q.getCorrectAnswer());
                questionMap.put("options", q.getOptions());
                questions.add(questionMap);
            }
            model.addAttribute("questions", questions);
            model.addAttribute("isAssignedTest", true);
            model.addAttribute("testId", test.getId());
            return "quiz";
        } else {
            // Handle random quiz
            List<Map<String, Object>> questions = quizService.fetchQuizQuestions(category, difficulty, amount);
            model.addAttribute("questions", questions);
            model.addAttribute("isAssignedTest", false);
            // Store questions and category in session for scoring
            session.setAttribute("randomQuizQuestions", questions);
            session.setAttribute("randomQuizCategory", category);
            return "quiz";
        }
    }

    // Submit quiz results and save score
    @PostMapping("/submit")
    @Transactional
    public String submitQuiz(
            @RequestParam("userAnswers") List<String> userAnswers,
            @RequestParam(value = "testId", required = false) Long testId,
            Model model,
            HttpSession session) {

        List<Map<String, Object>> questions;
        String category;
        if (testId != null) {
            // Assigned test: fetch questions from DB
            Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found"));
            questions = new ArrayList<>();
            for (Question q : test.getQuestions()) {
                Map<String, Object> questionMap = new HashMap<>();
                questionMap.put("question", q.getQuestionText());
                questionMap.put("correct_answer", q.getCorrectAnswer());
                questionMap.put("options", q.getOptions());
                questions.add(questionMap);
            }
            category = "Assigned Test";
        } else {
            // For random quiz, fetch questions from session
            questions = (List<Map<String, Object>>) session.getAttribute("randomQuizQuestions");
            category = (String) session.getAttribute("randomQuizCategory");
            if (questions == null || category == null) {
                model.addAttribute("error", "Session expired or quiz data not found. Please retake the quiz.");
                return "error";
            }
        }

        int score = 0;
        List<QuizResult> results = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            String userAnswer = i < userAnswers.size() ? userAnswers.get(i) : null;
            String correctAnswer = (String) questions.get(i).get("correct_answer");
            if (userAnswer != null && userAnswer.equals(correctAnswer)) {
                score++;
            }
            results.add(new QuizResult(
                    (String) questions.get(i).get("question"),
                    userAnswer,
                    correctAnswer
            ));
        }

        // Save the score to database
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (testId != null) {
            Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found"));
            QuizScore quizScore = new QuizScore(user, test, score, questions.size());
            quizScoreRepository.save(quizScore);
        } else {
            // Save random quiz score
            String categoryName = getCategoryName(category);
            QuizScore quizScore = new QuizScore(user, categoryName, score, questions.size());
            quizScoreRepository.save(quizScore);
        }

        model.addAttribute("score", score);
        model.addAttribute("totalQuestions", questions.size());
        model.addAttribute("results", results);
        model.addAttribute("category", testId != null ? "Assigned Test" : getCategoryName(category));

        return "thankyou";
    }

    // View all scores for current user
    @GetMapping("/scores")
    @Transactional(readOnly = true)
    public String viewScores(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<QuizScore> scores = quizScoreRepository.findByUserOrderByAttemptDateDesc(user);
        model.addAttribute("scores", scores);

        return "scores";
    }

    // Helper method to map category ID to name
    private String getCategoryName(String categoryId) {
        Map<String, String> categories = Map.ofEntries(
                Map.entry("9", "General Knowledge"),
                Map.entry("10", "Entertainment: Books"),
                Map.entry("assigned", "Assigned Test"),
                // ... all other category mappings ...
                Map.entry("32", "Entertainment: Cartoon & Animations")
        );
        return categories.getOrDefault(categoryId, "Unknown Category");
    }

    // Inner class for quiz results
    public static class QuizResult {
        private final String question;
        private final String userAnswer;
        private final String correctAnswer;

        public QuizResult(String question, String userAnswer, String correctAnswer) {
            this.question = question;
            this.userAnswer = userAnswer;
            this.correctAnswer = correctAnswer;
        }

        public String getQuestion() { return question; }
        public String getUserAnswer() { return userAnswer; }
        public String getCorrectAnswer() { return correctAnswer; }
    }
}
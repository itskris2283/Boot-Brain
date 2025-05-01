package com.example.theProject.controller;

import com.example.theProject.entity.QuizScore;
import com.example.theProject.entity.User;
import com.example.theProject.repository.QuizScoreRepository;
import com.example.theProject.repository.UserRepository;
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
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/quiz")
public class QuizController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuizScoreRepository quizScoreRepository;

    @Autowired
    private UserRepository userRepository;

    private List<Map<String, Object>> questions;
    private List<String> userAnswers = new ArrayList<>();
    private int score = 0;
    private String currentCategory;

    // Home page with scores preview
    @GetMapping("/home")
    public String showHomePage(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            List<QuizScore> recentScores = quizScoreRepository.findTop5ByUserOrderByAttemptDateDesc(user);
            model.addAttribute("recentScores", recentScores);
        }
        return "home";
    }

    // Start quiz with selected options
    @GetMapping("/start")
    public String startQuiz(
            @RequestParam("category") String category,
            @RequestParam("difficulty") String difficulty,
            @RequestParam("amount") int amount,
            Model model) {

        this.currentCategory = category;
        questions = quizService.fetchQuizQuestions(category, difficulty, amount);
        userAnswers.clear();
        score = 0;

        model.addAttribute("questions", questions);
        return "quiz";
    }

    // Submit quiz results and save score
    @PostMapping("/submit")
    @Transactional
    public String submitQuiz(
            @RequestParam("userAnswers") List<String> userAnswers,
            Model model) {

        // Calculate score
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

        QuizScore quizScore = new QuizScore(
                user,
                getCategoryName(currentCategory),
                score,
                questions.size()
        );
        quizScoreRepository.save(quizScore);

        // Add results to model
        model.addAttribute("score", score);
        model.addAttribute("totalQuestions", questions.size());
        model.addAttribute("results", results);
        model.addAttribute("category", getCategoryName(currentCategory));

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
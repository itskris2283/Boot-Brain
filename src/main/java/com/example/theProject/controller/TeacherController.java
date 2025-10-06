package com.example.theProject.controller;

import com.example.theProject.entity.*;
import com.example.theProject.repository.TestRepository;
import com.example.theProject.repository.QuestionRepository;
import com.example.theProject.repository.UserRepository;
import com.example.theProject.repository.QuizScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/api/teacher")
public class TeacherController {

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private QuizScoreRepository quizScoreRepository;

    @PostMapping("/tests")
    public ResponseEntity<?> createTest(@RequestBody Map<String, Object> payload) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            User teacher = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            if (teacher.getRole() != User.UserRole.TEACHER) {
                return ResponseEntity.badRequest().body("User is not a teacher");
            }

            String title = (String) payload.get("title");
            String startDateTimeStr = (String) payload.get("startDateTime");
            String endDateTimeStr = (String) payload.get("endDateTime");
            java.time.LocalDateTime startDateTime = java.time.LocalDateTime.parse(startDateTimeStr);
            java.time.LocalDateTime endDateTime = java.time.LocalDateTime.parse(endDateTimeStr);
            List<Map<String, Object>> questions = (List<Map<String, Object>>) payload.get("questions");

            Test test = new Test();
            test.setTitle(title);
            test.setTeacher(teacher);
            test.setStartDateTime(startDateTime);
            test.setEndDateTime(endDateTime);

            for (Map<String, Object> questionData : questions) {
                Question question = new Question();
                question.setQuestionText((String) questionData.get("questionText"));
                question.setCorrectAnswer((String) questionData.get("correctAnswer"));
                List<String> options = (List<String>) questionData.get("options");
                question.setOptions(options);
                test.addQuestion(question);
            }

            test = testRepository.save(test);
            return ResponseEntity.ok(Map.of(
                "testId", test.getId(),
                "accessCode", test.getAccessCode()
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error creating test: " + e.getMessage());
        }
    }

    @GetMapping("/tests")
    public String getTeacherTests(Model model) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            User teacher = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            if (teacher.getRole() != User.UserRole.TEACHER) {
                return "redirect:/quiz/home";
            }

            List<Test> tests = testRepository.findAll().stream()
                    .filter(test -> test.getTeacher().getId().equals(teacher.getId()))
                    .toList();

            // Robustly fetch scores for each test using the repository
            Map<Long, List<QuizScore>> testScores = new HashMap<>();
            for (Test test : tests) {
                List<QuizScore> scores = quizScoreRepository.findByTestIdOrderByAttemptDateDesc(test.getId());
                testScores.put(test.getId(), scores);
            }

            model.addAttribute("tests", tests);
            model.addAttribute("testScores", testScores);
            return "teacher-tests";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error fetching tests: " + e.getMessage());
            return "error";
        }
    }

    @DeleteMapping("/tests/{testId}")
    public ResponseEntity<?> deleteTest(@PathVariable Long testId) {
        try {
            Test test = testRepository.findById(testId)
                    .orElseThrow(() -> new RuntimeException("Test not found"));

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            User currentUser = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (currentUser.getRole() != User.UserRole.TEACHER || 
                !test.getTeacher().getId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest().body("Not authorized to delete this test");
            }

            testRepository.delete(test);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error deleting test: " + e.getMessage());
        }
    }

    @GetMapping("/all-scores")
    public String viewAllStudentScores(@RequestParam(value = "quizCode", required = false) String quizCode, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User teacher = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        if (teacher.getRole() != User.UserRole.TEACHER) {
            return "redirect:/quiz/home";
        }
        List<QuizScore> allScores = null;
        if (quizCode != null && !quizCode.isBlank()) {
            // Find the test by access code and teacher
            Test test = testRepository.findAll().stream()
                    .filter(t -> t.getAccessCode().equals(quizCode) && t.getTeacher().getId().equals(teacher.getId()))
                    .findFirst().orElse(null);
            if (test != null) {
                allScores = quizScoreRepository.findByTestIdOrderByAttemptDateDesc(test.getId());
            } else {
                allScores = java.util.Collections.emptyList();
            }
        }
        model.addAttribute("quizCode", quizCode);
        model.addAttribute("allScores", allScores);
        return "teacher-all-scores";
    }

    @GetMapping("/all-scores/excel")
    public ResponseEntity<byte[]> downloadAllStudentScoresExcel(@RequestParam(value = "quizCode", required = false) String quizCode) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User teacher = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        if (teacher.getRole() != User.UserRole.TEACHER) {
            return ResponseEntity.status(403).build();
        }
        List<QuizScore> allScores = new java.util.ArrayList<>();
        if (quizCode != null && !quizCode.isBlank()) {
            Test test = testRepository.findAll().stream()
                    .filter(t -> t.getAccessCode().equals(quizCode) && t.getTeacher().getId().equals(teacher.getId()))
                    .findFirst().orElse(null);
            if (test != null) {
                allScores = quizScoreRepository.findByTestIdOrderByAttemptDateDesc(test.getId());
            }
        }
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Student Scores");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Student");
            header.createCell(1).setCellValue("Test Title");
            header.createCell(2).setCellValue("Score");
            header.createCell(3).setCellValue("Date");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            int rowIdx = 1;
            for (QuizScore score : allScores) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(score.getUser().getUsername());
                row.createCell(1).setCellValue(score.getTest().getTitle());
                row.createCell(2).setCellValue(score.getScore() + "/" + score.getTotalQuestions());
                row.createCell(3).setCellValue(score.getAttemptDate().format(formatter));
            }
            for (int i = 0; i < 4; i++) sheet.autoSizeColumn(i);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            byte[] bytes = out.toByteArray();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=student_scores.xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
} 
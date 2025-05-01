// src/main/java/com/example/theProject/service/QuizScoreService.java
package com.example.theProject.service;

import com.example.theProject.entity.QuizScore;
import com.example.theProject.entity.User;
import com.example.theProject.repository.QuizScoreRepository;
import com.example.theProject.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class QuizScoreService {
    @Autowired
    private QuizScoreRepository quizScoreRepository;

    @Autowired
    private UserRepository userRepository;

    public void saveScore(String categoryName, int score, int totalQuestions) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        QuizScore quizScore = new QuizScore(user, categoryName, score, totalQuestions);
        quizScoreRepository.save(quizScore);
    }

    public List<QuizScore> getScoresForCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return quizScoreRepository.findByUser(user);
    }
}
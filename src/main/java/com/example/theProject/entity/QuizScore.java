// src/main/java/com/example/theProject/entity/QuizScore.java
package com.example.theProject.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_scores")
public class QuizScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "category_name", nullable = false)
    private String categoryName;

    @Column(nullable = false)
    private int score;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "attempt_date", nullable = false)
    private LocalDateTime attemptDate;

    @ManyToOne
    @JoinColumn(name = "test_id")
    private Test test;

    @Column(name = "is_assigned_test")
    private boolean isAssignedTest;

    // Constructors
    public QuizScore() {}

    public QuizScore(User user, String categoryName, int score, int totalQuestions) {
        this.user = user;
        this.categoryName = categoryName;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.attemptDate = LocalDateTime.now();
        this.isAssignedTest = false;
    }

    public QuizScore(User user, Test test, int score, int totalQuestions) {
        this.user = user;
        this.test = test;
        this.categoryName = "Assigned Test";
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.attemptDate = LocalDateTime.now();
        this.isAssignedTest = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public LocalDateTime getAttemptDate() {
        return attemptDate;
    }

    public void setAttemptDate(LocalDateTime attemptDate) {
        this.attemptDate = attemptDate;
    }

    public Test getTest() {
        return test;
    }

    public void setTest(Test test) {
        this.test = test;
    }

    public boolean isAssignedTest() {
        return isAssignedTest;
    }

    public void setAssignedTest(boolean assignedTest) {
        isAssignedTest = assignedTest;
    }
}
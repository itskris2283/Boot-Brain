package com.example.theProject.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    // Add to your User.java entity
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<QuizScore> quizScores = new ArrayList<>();

    public List<QuizScore> getQuizScores() {
        return quizScores;
    }

    public void addQuizScore(QuizScore quizScore) {
        quizScores.add(quizScore);
        quizScore.setUser(this);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
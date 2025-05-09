package com.example.theProject.repository;

import com.example.theProject.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long> {
    Optional<Test> findByAccessCode(String accessCode);
} 
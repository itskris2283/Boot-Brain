// src/main/java/com/example/theProject/repository/QuizScoreRepository.java
package com.example.theProject.repository;

import com.example.theProject.entity.QuizScore;
import com.example.theProject.entity.User;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

//public interface QuizScoreRepository extends CrudRepository<QuizScore, Long> {
//    List<QuizScore> findByUser(User user);
//}

public interface QuizScoreRepository extends CrudRepository<QuizScore, Long> {
    List<QuizScore> findByUser(User user);

    List<QuizScore> findTop5ByUserOrderByAttemptDateDesc(User user);

    List<QuizScore> findByUserOrderByAttemptDateDesc(User user);
}
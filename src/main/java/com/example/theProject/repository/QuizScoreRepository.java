// src/main/java/com/example/theProject/repository/QuizScoreRepository.java
package com.example.theProject.repository;

import com.example.theProject.entity.QuizScore;
import com.example.theProject.entity.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

//public interface QuizScoreRepository extends CrudRepository<QuizScore, Long> {
//    List<QuizScore> findByUser(User user);
//}

public interface QuizScoreRepository extends CrudRepository<QuizScore, Long> {
    List<QuizScore> findByUser(User user);

    List<QuizScore> findTop5ByUserOrderByAttemptDateDesc(User user);

    List<QuizScore> findByUserOrderByAttemptDateDesc(User user);

    List<QuizScore> findByTestIdOrderByAttemptDateDesc(Long testId);

    @Query("SELECT qs FROM QuizScore qs JOIN qs.test t WHERE t.teacher.id = :teacherId AND qs.attemptDate >= :since ORDER BY qs.attemptDate DESC")
    List<QuizScore> findRecentScoresForTeacher(@Param("teacherId") Long teacherId, @Param("since") LocalDateTime since);
}
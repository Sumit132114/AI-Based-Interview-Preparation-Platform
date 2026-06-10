package com.interviewprep.repository;

import com.interviewprep.model.InterviewSession;
import com.interviewprep.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

    List<InterviewSession> findByUserOrderByCreatedAtDesc(User user);

    List<InterviewSession> findByUserAndStatusOrderByCreatedAtDesc(User user, InterviewSession.SessionStatus status);

    @Query("SELECT s FROM InterviewSession s WHERE s.user = :user AND s.status = 'COMPLETED' ORDER BY s.createdAt DESC")
    List<InterviewSession> findCompletedSessionsByUser(User user);

    @Query("SELECT AVG(s.overallScore) FROM InterviewSession s WHERE s.user = :user AND s.status = 'COMPLETED'")
    Optional<Double> findAverageScoreByUser(User user);

    @Query("SELECT COUNT(s) FROM InterviewSession s WHERE s.user = :user AND s.status = 'COMPLETED'")
    long countCompletedSessionsByUser(User user);

    List<InterviewSession> findByUserAndTopicAndStatus(User user, String topic, InterviewSession.SessionStatus status);
}

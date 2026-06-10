package com.interviewprep.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String topic;          // "Java OOP", "Spring Boot", "System Design"

    private String difficulty;     // "easy", "medium", "hard"

    private String sessionType;    // "technical", "hr", "behavioral", "mixed"

    private Integer totalQuestions;

    private Integer correctAnswers;

    private Double overallScore;   // 0-100

    private String feedback;       // AI-generated summary feedback

    @Enumerated(EnumType.STRING)
    private SessionStatus status;  // PENDING, IN_PROGRESS, COMPLETED

    private String mongoSessionId; // Reference to MongoDB document with full Q&A

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    public enum SessionStatus {
        PENDING, IN_PROGRESS, COMPLETED
    }
}

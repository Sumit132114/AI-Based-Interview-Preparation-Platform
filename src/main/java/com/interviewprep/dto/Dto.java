package com.interviewprep.dto;

import com.interviewprep.model.InterviewSession;
import com.interviewprep.model.SessionDetail;
import com.interviewprep.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class Dto {

    // ============================
    // Auth DTOs
    // ============================

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class RegisterRequest {
        @NotBlank @Size(min = 3, max = 50)
        private String username;
        @Email @NotBlank
        private String email;
        @NotBlank @Size(min = 6)
        private String password;
        private String fullName;
        private String targetRole;
        private String experienceLevel;
        private String techStack;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank private String usernameOrEmail;
        @NotBlank private String password;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AuthResponse {
        private String accessToken;
        private String tokenType;
        private UserSummary user;
    }

    // ============================
    // User DTOs
    // ============================

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UserSummary {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private String targetRole;
        private String experienceLevel;
        private String techStack;
        private Set<User.Role> roles;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UpdateProfileRequest {
        private String fullName;
        private String targetRole;
        private String experienceLevel;
        private String techStack;
    }

    // ============================
    // Session DTOs
    // ============================

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CreateSessionRequest {
        @NotBlank private String topic;
        private String difficulty;       // easy, medium, hard
        private String sessionType;      // technical, hr, behavioral, mixed
        private Integer totalQuestions;  // default 10
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SessionResponse {
        private Long id;
        private String topic;
        private String difficulty;
        private String sessionType;
        private Integer totalQuestions;
        private Integer correctAnswers;
        private Double overallScore;
        private String feedback;
        private InterviewSession.SessionStatus status;
        private String mongoSessionId;
        private LocalDateTime createdAt;
        private LocalDateTime completedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SubmitAnswerRequest {
        @NotBlank private String answer;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class QuestionResponse {
        private int questionNumber;
        private int totalQuestions;
        private String question;
        private String topic;
        private String difficulty;
        private boolean isLastQuestion;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AnswerEvaluationResponse {
        private int questionNumber;
        private String aiEvaluation;
        private String idealAnswer;
        private Double score;
        private List<String> tags;
        private boolean sessionComplete;
        private String nextQuestion;
    }

    // ============================
    // Dashboard DTOs
    // ============================

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DashboardStats {
        private long totalSessions;
        private Double averageScore;
        private String strongestTopic;
        private String weakestTopic;
        private List<TopicPerformance> topicBreakdown;
        private List<SessionResponse> recentSessions;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TopicPerformance {
        private String topic;
        private long sessionCount;
        private Double averageScore;
    }

    // ============================
    // AI Chat DTO
    // ============================

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChatRequest {
        @NotBlank private String message;
        private String context; // e.g. topic, role
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChatResponse {
        private String reply;
        private LocalDateTime timestamp;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DetailedSessionResponse {
        private Long id;
        private String topic;
        private String difficulty;
        private String sessionType;
        private Double overallScore;
        private String feedback;
        private InterviewSession.SessionStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime completedAt;
        private List<SessionDetail.QuestionAnswer> questionAnswers;
    }
}

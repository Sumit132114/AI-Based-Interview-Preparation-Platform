package com.interviewprep.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "session_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionDetail {

    @Id
    private String id;

    private Long postgresSessionId;

    private Long userId;

    private String topic;

    private String difficulty;

    private String sessionType;

    @Builder.Default
    private List<QuestionAnswer> questionAnswers = new ArrayList<>();

    private String conversationSummary;

    private LocalDateTime createdAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QuestionAnswer {
        private int questionNumber;
        private String question;
        private String userAnswer;
        private String aiEvaluation;
        private String idealAnswer;
        private Double score;          // 0-10
        private List<String> tags;     // ["java", "oop", "polymorphism"]
        private LocalDateTime answeredAt;
    }
}

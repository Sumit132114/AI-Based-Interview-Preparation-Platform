package com.interviewprep.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewprep.dto.Dto;
import com.interviewprep.model.InterviewSession;
import com.interviewprep.model.SessionDetail;
import com.interviewprep.model.User;
import com.interviewprep.repository.InterviewSessionRepository;
import com.interviewprep.repository.SessionDetailRepository;
import com.interviewprep.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InterviewSessionService {

    private static final Logger logger = LoggerFactory.getLogger(InterviewSessionService.class);

    @Autowired private InterviewSessionRepository sessionRepository;
    @Autowired private SessionDetailRepository sessionDetailRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private AIService aiService;
    @Autowired private ObjectMapper objectMapper;

    /**
     * Create a new interview session and generate the first question.
     */
    @Transactional
    public Dto.QuestionResponse startSession(String username, Dto.CreateSessionRequest request) {
        User user = getUser(username);

        int totalQuestions = request.getTotalQuestions() != null ? request.getTotalQuestions() : 10;
        String difficulty = request.getDifficulty() != null ? request.getDifficulty() : "medium";
        String sessionType = request.getSessionType() != null ? request.getSessionType() : "technical";

        // Create PostgreSQL session record
        InterviewSession session = InterviewSession.builder()
                .user(user)
                .topic(request.getTopic())
                .difficulty(difficulty)
                .sessionType(sessionType)
                .totalQuestions(totalQuestions)
                .correctAnswers(0)
                .status(InterviewSession.SessionStatus.IN_PROGRESS)
                .build();
        session = sessionRepository.save(session);

        // Create MongoDB detail record
        SessionDetail detail = SessionDetail.builder()
                .postgresSessionId(session.getId())
                .userId(user.getId())
                .topic(request.getTopic())
                .difficulty(difficulty)
                .sessionType(sessionType)
                .questionAnswers(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();
        detail = sessionDetailRepository.save(detail);

        // Save MongoDB reference
        session.setMongoSessionId(detail.getId());
        sessionRepository.save(session);

        // Generate first question
        String question = aiService.generateQuestion(
                request.getTopic(), difficulty, sessionType,
                1, totalQuestions, user.getExperienceLevel(), "");

        return Dto.QuestionResponse.builder()
                .questionNumber(1)
                .totalQuestions(totalQuestions)
                .question(question)
                .topic(request.getTopic())
                .difficulty(difficulty)
                .isLastQuestion(totalQuestions == 1)
                .build();
    }

    /**
     * Submit an answer, evaluate it via AI, persist the result, and return the next question (or complete session).
     */
    @Transactional
    public Dto.AnswerEvaluationResponse submitAnswer(String username, Long sessionId, Dto.SubmitAnswerRequest request) {
        User user = getUser(username);
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Access denied");
        }

        SessionDetail detail = sessionDetailRepository.findByPostgresSessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session detail not found"));

        int currentQNum = detail.getQuestionAnswers().size() + 1;

        // Get the current question text (last unanswered question)
        // We store it in the previous step; re-generate for evaluation context
        String previousQs = buildPreviousQuestionsString(detail.getQuestionAnswers());

        String currentQuestion;
        if (detail.getQuestionAnswers().isEmpty()) {
            currentQuestion = aiService.generateQuestion(
                    session.getTopic(), session.getDifficulty(), session.getSessionType(),
                    1, session.getTotalQuestions(), user.getExperienceLevel(), "");
        } else {
            SessionDetail.QuestionAnswer lastQA = detail.getQuestionAnswers().get(detail.getQuestionAnswers().size() - 1);
            currentQuestion = lastQA.getAiEvaluation() != null ? lastQA.getQuestion() : "Unknown question";
        }

        // The question is stored when we generate the next one; get the pending question
        // A cleaner design stores questions in MongoDB; here we re-derive
        // For robustness, find the question that doesn't have a user answer yet
        String questionToEvaluate = getUnansweredQuestion(detail, session, user, currentQNum);

        // Evaluate the answer
        String evaluationJson = aiService.evaluateAnswer(
                questionToEvaluate, request.getAnswer(),
                session.getTopic(), session.getDifficulty(), user.getExperienceLevel());

        // Parse AI JSON response
        double score = 7.0;
        String evaluation = "Good answer.";
        String idealAnswer = "N/A";
        List<String> tags = new ArrayList<>();
        boolean isCorrect = true;

        try {
            JsonNode node = objectMapper.readTree(evaluationJson);
            score = node.path("score").asDouble(7.0);
            evaluation = node.path("evaluation").asText("Good answer.");
            idealAnswer = node.path("idealAnswer").asText("N/A");
            isCorrect = node.path("isCorrect").asBoolean(score >= 6);
            node.path("tags").forEach(t -> tags.add(t.asText()));
        } catch (Exception e) {
            logger.warn("Failed to parse AI evaluation JSON; using defaults. Raw: {}", evaluationJson);
        }

        // Persist Q&A to MongoDB
        SessionDetail.QuestionAnswer qa = SessionDetail.QuestionAnswer.builder()
                .questionNumber(currentQNum)
                .question(questionToEvaluate)
                .userAnswer(request.getAnswer())
                .aiEvaluation(evaluation)
                .idealAnswer(idealAnswer)
                .score(score)
                .tags(tags)
                .answeredAt(LocalDateTime.now())
                .build();

        detail.getQuestionAnswers().add(qa);
        sessionDetailRepository.save(detail);

        // Update correct answers count
        if (isCorrect) {
            session.setCorrectAnswers(session.getCorrectAnswers() + 1);
        }
        sessionRepository.save(session);

        boolean isLastQuestion = currentQNum >= session.getTotalQuestions();

        String nextQuestion = null;
        if (!isLastQuestion) {
            String allPrev = buildPreviousQuestionsString(detail.getQuestionAnswers());
            nextQuestion = aiService.generateQuestion(
                    session.getTopic(), session.getDifficulty(), session.getSessionType(),
                    currentQNum + 1, session.getTotalQuestions(),
                    user.getExperienceLevel(), allPrev);
        } else {
            completeSession(session, detail, user);
        }

        return Dto.AnswerEvaluationResponse.builder()
                .questionNumber(currentQNum)
                .aiEvaluation(evaluation)
                .idealAnswer(idealAnswer)
                .score(score)
                .tags(tags)
                .sessionComplete(isLastQuestion)
                .nextQuestion(nextQuestion)
                .build();
    }

    private void completeSession(InterviewSession session, SessionDetail detail, User user) {
        // Calculate overall score
        double avg = detail.getQuestionAnswers().stream()
                .mapToDouble(qa -> qa.getScore() != null ? qa.getScore() : 0)
                .average().orElse(0);
        double overallScore = avg * 10; // scale 0-10 → 0-100

        // Generate feedback
        String qaSummary = detail.getQuestionAnswers().stream()
                .map(qa -> "Q: " + qa.getQuestion() + "\nA: " + qa.getUserAnswer() + "\nScore: " + qa.getScore())
                .collect(Collectors.joining("\n\n"));

        String feedback = aiService.generateSessionFeedback(
                session.getTopic(), session.getSessionType(),
                overallScore, session.getTotalQuestions(),
                session.getCorrectAnswers(), qaSummary);

        session.setOverallScore(overallScore);
        session.setFeedback(feedback);
        session.setStatus(InterviewSession.SessionStatus.COMPLETED);
        session.setCompletedAt(LocalDateTime.now());
        sessionRepository.save(session);

        detail.setConversationSummary(feedback);
        sessionDetailRepository.save(detail);
    }

    public List<Dto.SessionResponse> getUserSessions(String username) {
        User user = getUser(username);
        return sessionRepository.findByUserOrderByCreatedAtDesc(user)
                .stream().map(this::toSessionResponse).collect(Collectors.toList());
    }

    public Dto.DetailedSessionResponse getSessionDetail(String username, Long sessionId) {
        User user = getUser(username);
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        if (!session.getUser().getId().equals(user.getId())) throw new SecurityException("Access denied");

        SessionDetail detail = sessionDetailRepository.findByPostgresSessionId(sessionId).orElse(null);

        return Dto.DetailedSessionResponse.builder()
                .id(session.getId())
                .topic(session.getTopic())
                .difficulty(session.getDifficulty())
                .sessionType(session.getSessionType())
                .overallScore(session.getOverallScore())
                .feedback(session.getFeedback())
                .status(session.getStatus())
                .createdAt(session.getCreatedAt())
                .completedAt(session.getCompletedAt())
                .questionAnswers(detail != null ? detail.getQuestionAnswers() : List.of())
                .build();
    }

    public Dto.DashboardStats getDashboardStats(String username) {
        User user = getUser(username);
        long total = sessionRepository.countCompletedSessionsByUser(user);
        Double avg = sessionRepository.findAverageScoreByUser(user).orElse(0.0);
        List<Dto.SessionResponse> recent = sessionRepository.findByUserOrderByCreatedAtDesc(user)
                .stream().limit(5).map(this::toSessionResponse).collect(Collectors.toList());

        return Dto.DashboardStats.builder()
                .totalSessions(total)
                .averageScore(avg)
                .recentSessions(recent)
                .topicBreakdown(List.of())
                .build();
    }

    // -------------------------
    // Utility
    // -------------------------

    private String getUnansweredQuestion(SessionDetail detail, InterviewSession session, User user, int qNum) {
        // Check if there's a stored question without an answer
        if (!detail.getQuestionAnswers().isEmpty()) {
            SessionDetail.QuestionAnswer last = detail.getQuestionAnswers().get(detail.getQuestionAnswers().size() - 1);
            if (last.getUserAnswer() == null) {
                return last.getQuestion();
            }
        }
        // Re-generate (idempotent-ish since same parameters)
        return aiService.generateQuestion(
                session.getTopic(), session.getDifficulty(), session.getSessionType(),
                qNum, session.getTotalQuestions(), user.getExperienceLevel(),
                buildPreviousQuestionsString(detail.getQuestionAnswers()));
    }

    private String buildPreviousQuestionsString(List<SessionDetail.QuestionAnswer> qas) {
        if (qas == null || qas.isEmpty()) return "";
        return qas.stream()
                .map(qa -> qa.getQuestionNumber() + ". " + qa.getQuestion())
                .collect(Collectors.joining("\n"));
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private Dto.SessionResponse toSessionResponse(InterviewSession s) {
        return Dto.SessionResponse.builder()
                .id(s.getId())
                .topic(s.getTopic())
                .difficulty(s.getDifficulty())
                .sessionType(s.getSessionType())
                .totalQuestions(s.getTotalQuestions())
                .correctAnswers(s.getCorrectAnswers())
                .overallScore(s.getOverallScore())
                .feedback(s.getFeedback())
                .status(s.getStatus())
                .mongoSessionId(s.getMongoSessionId())
                .createdAt(s.getCreatedAt())
                .completedAt(s.getCompletedAt())
                .build();
    }
}

package com.interviewprep.service;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    private static final Logger logger = LoggerFactory.getLogger(AIService.class);

    @Autowired
    private OpenAiChatModel chatModel;

    /**
     * Generate an interview question for the given topic, difficulty, session type,
     * and question number. Returns plain question text.
     */
    public String generateQuestion(String topic, String difficulty, String sessionType,
                                    int questionNumber, int totalQuestions,
                                    String experienceLevel, String previousQuestions) {
        String prompt = buildQuestionPrompt(topic, difficulty, sessionType,
                questionNumber, totalQuestions, experienceLevel, previousQuestions);
        return callAI(prompt);
    }

    /**
     * Evaluate the user's answer and return structured JSON.
     */
    public String evaluateAnswer(String question, String userAnswer, String topic,
                                  String difficulty, String experienceLevel) {
        String prompt = buildEvaluationPrompt(question, userAnswer, topic, difficulty, experienceLevel);
        return callAI(prompt);
    }

    /**
     * Generate an overall session summary and feedback.
     */
    public String generateSessionFeedback(String topic, String sessionType,
                                           double overallScore, int totalQuestions,
                                           int correctAnswers, String qaSummary) {
        String prompt = String.format("""
                You are a senior technical interviewer.
                The candidate just completed an interview session.
                
                Topic: %s
                Session Type: %s
                Score: %.1f/100
                Questions Answered: %d/%d
                
                Q&A Summary:
                %s
                
                Provide a concise, actionable feedback (3-5 sentences) covering:
                1. What the candidate did well
                2. Key areas for improvement
                3. Specific resources or actions to improve
                
                Keep it encouraging but honest.
                """, topic, sessionType, overallScore, correctAnswers, totalQuestions, qaSummary);
        return callAI(prompt);
    }

    /**
     * General-purpose AI chat for the assistant feature.
     */
    public String chat(String userMessage, String context) {
        String prompt = String.format("""
                You are an expert interview coach and mentor specializing in software engineering interviews.
                Context: %s
                
                User question: %s
                
                Provide a helpful, concise, and practical answer. Include examples where relevant.
                """, context != null ? context : "general interview preparation", userMessage);
        return callAI(prompt);
    }

    // -------------------------
    // Private helpers
    // -------------------------

    private String callAI(String prompt) {
        try {
            Response<AiMessage> response = chatModel.generate(UserMessage.from(prompt));
            return response.content().text();
        } catch (Exception e) {
            logger.error("AI call failed: {}", e.getMessage(), e);
            return "I'm sorry, I couldn't generate a response at this time. Please try again.";
        }
    }

    private String buildQuestionPrompt(String topic, String difficulty, String sessionType,
                                        int questionNumber, int totalQuestions,
                                        String experienceLevel, String previousQuestions) {
        return String.format("""
                You are a senior technical interviewer conducting a %s interview.
                
                Topic: %s
                Difficulty: %s
                Candidate Experience Level: %s
                Question %d of %d
                
                Previously asked questions (DO NOT repeat these):
                %s
                
                Generate ONE clear, concise interview question appropriate for this context.
                For 'technical' type: ask about code, concepts, or problem-solving.
                For 'behavioral' type: ask about past experience using STAR format.
                For 'hr' type: ask about motivation, culture fit, or career goals.
                For 'system design' type: ask about architecture or design trade-offs.
                
                Return ONLY the question text, no preamble, no numbering.
                """,
                sessionType, topic, difficulty, experienceLevel != null ? experienceLevel : "fresher",
                questionNumber, totalQuestions,
                previousQuestions != null && !previousQuestions.isEmpty() ? previousQuestions : "None");
    }

    private String buildEvaluationPrompt(String question, String userAnswer, String topic,
                                          String difficulty, String experienceLevel) {
        return String.format("""
                You are evaluating an interview answer. Respond ONLY in valid JSON with no extra text.
                
                Question: %s
                Topic: %s
                Difficulty: %s
                Candidate Level: %s
                Candidate's Answer: %s
                
                Evaluate and return this exact JSON structure:
                {
                  "score": <number 0-10>,
                  "evaluation": "<2-3 sentence evaluation of the answer>",
                  "idealAnswer": "<concise ideal answer in 3-5 sentences>",
                  "tags": ["<relevant concept tag>", "<another tag>"],
                  "isCorrect": <true if score >= 6>
                }
                """,
                question, topic, difficulty, experienceLevel != null ? experienceLevel : "fresher", userAnswer);
    }
}

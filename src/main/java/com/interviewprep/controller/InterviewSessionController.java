package com.interviewprep.controller;

import com.interviewprep.dto.Dto;
import com.interviewprep.service.InterviewSessionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class InterviewSessionController {

    @Autowired
    private InterviewSessionService sessionService;

    /**
     * Start a new interview session. Returns the first question.
     */
    @PostMapping("/start")
    public ResponseEntity<Dto.QuestionResponse> startSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody Dto.CreateSessionRequest request) {
        return ResponseEntity.ok(sessionService.startSession(userDetails.getUsername(), request));
    }

    /**
     * Submit an answer for the current question in a session.
     * Returns AI evaluation + next question (if not last).
     */
    @PostMapping("/{sessionId}/answer")
    public ResponseEntity<Dto.AnswerEvaluationResponse> submitAnswer(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long sessionId,
            @Valid @RequestBody Dto.SubmitAnswerRequest request) {
        return ResponseEntity.ok(sessionService.submitAnswer(userDetails.getUsername(), sessionId, request));
    }

    /**
     * Get all sessions for the logged-in user.
     */
    @GetMapping
    public ResponseEntity<List<Dto.SessionResponse>> getSessions(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(sessionService.getUserSessions(userDetails.getUsername()));
    }

    /**
     * Get full detail (including Q&A) for a specific session.
     */
    @GetMapping("/{sessionId}")
    public ResponseEntity<Dto.DetailedSessionResponse> getSessionDetail(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(sessionService.getSessionDetail(userDetails.getUsername(), sessionId));
    }

    /**
     * Dashboard stats for the logged-in user.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Dto.DashboardStats> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(sessionService.getDashboardStats(userDetails.getUsername()));
    }
}

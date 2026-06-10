package com.interviewprep.controller;

import com.interviewprep.dto.Dto;
import com.interviewprep.service.AIService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/ai")
public class AIChatController {

    @Autowired
    private AIService aiService;

    @PostMapping("/chat")
    public ResponseEntity<Dto.ChatResponse> chat(@Valid @RequestBody Dto.ChatRequest request) {
        String reply = aiService.chat(request.getMessage(), request.getContext());
        return ResponseEntity.ok(Dto.ChatResponse.builder()
                .reply(reply)
                .timestamp(LocalDateTime.now())
                .build());
    }
}

package com.interviewprep.controller;

import com.interviewprep.dto.Dto;
import com.interviewprep.model.User;
import com.interviewprep.repository.UserRepository;
import com.interviewprep.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired private UserRepository userRepository;
    @Autowired private AuthService authService;

    @GetMapping("/me")
    public ResponseEntity<Dto.UserSummary> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return ResponseEntity.ok(authService.toUserSummary(user));
    }

    @PutMapping("/me")
    public ResponseEntity<Dto.UserSummary> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Dto.UpdateProfileRequest request) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getTargetRole() != null) user.setTargetRole(request.getTargetRole());
        if (request.getExperienceLevel() != null) user.setExperienceLevel(request.getExperienceLevel());
        if (request.getTechStack() != null) user.setTechStack(request.getTechStack());

        userRepository.save(user);
        return ResponseEntity.ok(authService.toUserSummary(user));
    }
}

package com.interviewprep.service;

import com.interviewprep.dto.Dto;
import com.interviewprep.model.User;
import com.interviewprep.repository.UserRepository;
import com.interviewprep.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtTokenProvider tokenProvider;

    public Dto.AuthResponse register(Dto.RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .targetRole(request.getTargetRole())
                .experienceLevel(request.getExperienceLevel())
                .techStack(request.getTechStack())
                .roles(Set.of(User.Role.ROLE_USER))
                .build();

        userRepository.save(user);

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        String token = tokenProvider.generateToken(auth);

        return Dto.AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .user(toUserSummary(user))
                .build();
    }

    public Dto.AuthResponse login(Dto.LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(auth);
        String token = tokenProvider.generateToken(auth);

        User user = userRepository.findByUsername(request.getUsernameOrEmail())
                .or(() -> userRepository.findByEmail(request.getUsernameOrEmail()))
                .orElseThrow();

        return Dto.AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .user(toUserSummary(user))
                .build();
    }

    public Dto.UserSummary toUserSummary(User user) {
        return Dto.UserSummary.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .targetRole(user.getTargetRole())
                .experienceLevel(user.getExperienceLevel())
                .techStack(user.getTechStack())
                .roles(user.getRoles())
                .build();
    }
}

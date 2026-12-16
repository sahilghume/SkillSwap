package com.skillswap.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.skillswap.coustom.exception.ResourceNotFoundException;
import com.skillswap.dto.FeedbackCreateDTO;
import com.skillswap.dto.FeedbackDTO;
import com.skillswap.entities.User;
import com.skillswap.repositories.UserRepository;
import com.skillswap.services.FeedbackService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final UserRepository userRepository;

    @PostMapping("/submit")
    public ResponseEntity<FeedbackDTO> submitFeedback(
            @Valid @RequestBody FeedbackCreateDTO dto,
            Authentication authentication) {

        String email = authentication.getName();

        User reviewer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        FeedbackDTO response =
                feedbackService.submitFeedback(dto, reviewer);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    
    @GetMapping("/submitted")
    public ResponseEntity<List<FeedbackDTO>> getSubmittedFeedback(
            Authentication authentication) {

        String email = authentication.getName();

        User reviewer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        List<FeedbackDTO> feedback =
                feedbackService.getSubmittedFeedback(reviewer);

        return ResponseEntity.ok(feedback);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FeedbackDTO>> getReceivedFeedback(
            @PathVariable Long userId) {

        User reviewee = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        List<FeedbackDTO> feedback =
                feedbackService.getReceivedFeedback(reviewee);

        return ResponseEntity.ok(feedback);
    }
    
    @GetMapping("/user/{userId}/rating")
    public ResponseEntity<Double> getAverageRating(
            @PathVariable Long userId) {

        User reviewee = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Double averageRating =
                feedbackService.getAverageRating(reviewee);

        return ResponseEntity.ok(averageRating);
    }
}
package com.skillswap.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.skillswap.coustom.exception.ResourceNotFoundException;
import com.skillswap.dto.ExchangeRequestCreateDTO;
import com.skillswap.dto.ExchangeRequestDTO;
import com.skillswap.entities.ExchangeRequest;
import com.skillswap.entities.User;
import com.skillswap.entities.RequestStatus;
import com.skillswap.repositories.UserRepository;
import com.skillswap.services.ExchangeRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/exchange-requests")
public class ExchangeRequestController {

    private final ExchangeRequestService exchangeRequestService;
    private final UserRepository userRepository;

    
    @PostMapping("/send")
    public ResponseEntity<ExchangeRequestDTO> sendRequest(
            @Valid @RequestBody ExchangeRequestCreateDTO dto,
            Authentication authentication) {

        String email = authentication.getName();

        User sender = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));

        ExchangeRequestDTO response =
                exchangeRequestService.sendRequest(dto, sender);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    
    @GetMapping("/sent")
    public ResponseEntity<List<ExchangeRequestDTO>> getSentRequests(
            Authentication authentication) {

        String email = authentication.getName();

        User sender = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<ExchangeRequestDTO> requests =
                exchangeRequestService.getSentRequests(sender);

        return ResponseEntity.ok(requests);
    }
    
    
    @GetMapping("/received")
    public ResponseEntity<List<ExchangeRequestDTO>> getReceivedRequests(
            Authentication authentication) {

        String email = authentication.getName();

        User receiver = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<ExchangeRequestDTO> requests =
                exchangeRequestService.getReceivedRequests(receiver);

        return ResponseEntity.ok(requests);
    }
    
    @GetMapping("/received/status/{status}")
    public ResponseEntity<List<ExchangeRequestDTO>> getReceivedRequestsByStatus(
            @PathVariable RequestStatus status,
            Authentication authentication) {

        String email = authentication.getName();

        User receiver = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<ExchangeRequestDTO> requests =
                exchangeRequestService.getReceivedRequestsByStatus(
                        receiver, status);

        return ResponseEntity.ok(requests);
    }
    
    @GetMapping("/sent/status/{status}")
    public ResponseEntity<List<ExchangeRequestDTO>> getSentRequestsByStatus(
            @PathVariable RequestStatus status,
            Authentication authentication) {

        String email = authentication.getName();

        User sender = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<ExchangeRequestDTO> requests =
                exchangeRequestService.getSentRequestsByStatus(
                        sender, status);

        return ResponseEntity.ok(requests);
    }
    
    @PutMapping("/{id}/accept")
    public ResponseEntity<ExchangeRequestDTO> acceptRequest(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        User receiver = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        ExchangeRequestDTO response =
                exchangeRequestService.acceptRequest(id, receiver);

        return ResponseEntity.ok(response);
    }
    
    
    @PutMapping("/{id}/reject")
    public ResponseEntity<ExchangeRequestDTO> rejectRequest(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        User receiver = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        ExchangeRequestDTO response =
                exchangeRequestService.rejectRequest(id, receiver);

        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ExchangeRequestDTO> cancelRequest(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        User sender = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        ExchangeRequestDTO response =
                exchangeRequestService.cancelRequest(id, sender);

        return ResponseEntity.ok(response);
    }

}
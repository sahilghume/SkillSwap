
package com.skillswap.services;

import java.util.List;

import com.skillswap.coustom.exception.ResourceNotFoundException;
import com.skillswap.dto.ExchangeRequestCreateDTO;
import com.skillswap.dto.ExchangeRequestDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillswap.entities.ExchangeRequest;
import com.skillswap.entities.RequestStatus;
import com.skillswap.entities.Skill;
import com.skillswap.entities.SkillType;
import com.skillswap.entities.User;
import com.skillswap.repositories.ExchangeRequestRepository;
import com.skillswap.repositories.SkillRepository;
import com.skillswap.repositories.UserRepository;
import com.skillswap.repositories.UserSkillRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ExchangeRequestService {

    private final ExchangeRequestRepository exchangeRequestRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    

@Transactional
public ExchangeRequestDTO sendRequest(
        ExchangeRequestCreateDTO dto,
        User sender) {

    // 1. Find receiver
    User receiver = userRepository.findById(dto.getReceiverId())
            .orElseThrow(() ->
                new ResourceNotFoundException("Receiver not found"));

    // 2. Prevent sending request to yourself
    if (sender.getId().equals(receiver.getId())) {
        throw new IllegalArgumentException(
                "You cannot send an exchange request to yourself");
    }

    // 3. Find offered skill
    Skill offeredSkill = skillRepository
            .findById(dto.getOfferedSkillId())
            .orElseThrow(() ->
                new ResourceNotFoundException("Offered skill not found"));

    // 4. Find requested skill
    Skill requestedSkill = skillRepository
            .findById(dto.getRequestedSkillId())
            .orElseThrow(() ->
                new ResourceNotFoundException("Requested skill not found"));

    // 5. Check whether sender teaches the offered skill
    boolean senderCanTeach = userSkillRepository
            .existsByUserAndSkillAndSkillType(
                    sender, offeredSkill, SkillType.TEACH);

    if (!senderCanTeach) {
        throw new IllegalArgumentException(
                "You must teach the skill you are offering");
    }

    // 6. Check whether receiver teaches the requested skill
    boolean receiverCanTeach = userSkillRepository
            .existsByUserAndSkillAndSkillType(
                    receiver, requestedSkill, SkillType.TEACH);

    if (!receiverCanTeach) {
        throw new IllegalArgumentException(
                "Receiver does not teach the requested skill");
    }

    // 7. Prevent duplicate pending requests
    boolean exists = requestAlreadyExists(
            sender, receiver, RequestStatus.PENDING);

    if (exists) {
        throw new IllegalArgumentException(
                "A pending request already exists between these users");
    }

    // 8. Create ExchangeRequest entity
    ExchangeRequest request = new ExchangeRequest();

    request.setSender(sender);
    request.setReceiver(receiver);
    request.setOfferedSkill(offeredSkill);
    request.setRequestedSkill(requestedSkill);
    request.setStatus(RequestStatus.PENDING);

    // 9. Save request
    ExchangeRequest savedRequest =
            exchangeRequestRepository.save(request);

    // 10. Convert entity into response DTO
    return convertToDTO(savedRequest);
}

    
    @Transactional(readOnly = true)
    public List<ExchangeRequestDTO> getSentRequests(User sender) {

        return exchangeRequestRepository.findBySender(sender)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
    
    public List<ExchangeRequestDTO> getReceivedRequests(User receiver) {

        return exchangeRequestRepository.findByReceiver(receiver)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
    
    public List<ExchangeRequestDTO> getReceivedRequestsByStatus(
            User receiver, RequestStatus status) {

        return exchangeRequestRepository
                .findByReceiverAndStatus(receiver, status)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
    
    public List<ExchangeRequestDTO> getSentRequestsByStatus(
            User sender, RequestStatus status) {

        return exchangeRequestRepository
                .findBySenderAndStatus(sender, status)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
    
    public boolean requestAlreadyExists(
            User sender,
            User receiver,
            RequestStatus status) {

        return exchangeRequestRepository
                .existsBySenderAndReceiverAndStatus(
                        sender, receiver, status);
    }
    
    
    public ExchangeRequestDTO acceptRequest(Long requestId, User receiver) {

        ExchangeRequest request = exchangeRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Request not found"));

        if (!request.getReceiver().getId().equals(receiver.getId())) {
            throw new RuntimeException(
                    "You are not authorized to accept this request");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending requests can be accepted");
        }

        request.setStatus(RequestStatus.ACCEPTED);

        ExchangeRequest savedRequest =
                exchangeRequestRepository.save(request);

        return convertToDTO(savedRequest);
    }
    
    
    public ExchangeRequestDTO rejectRequest(Long requestId, User receiver) {

        ExchangeRequest request = exchangeRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Request not found"));

        if (!request.getReceiver().getId().equals(receiver.getId())) {
            throw new RuntimeException(
                    "You are not authorized to reject this request");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending requests can be rejected");
        }

        request.setStatus(RequestStatus.REJECTED);

        ExchangeRequest savedRequest =
                exchangeRequestRepository.save(request);

        return convertToDTO(savedRequest);
    }
    
    
    public ExchangeRequestDTO cancelRequest(Long requestId, User sender) {

        ExchangeRequest request = exchangeRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Request not found"));

        if (!request.getSender().getId().equals(sender.getId())) {
            throw new RuntimeException(
                    "You are not authorized to cancel this request");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending requests can be cancelled");
        }

        request.setStatus(RequestStatus.CANCELLED);

        ExchangeRequest savedRequest =
                exchangeRequestRepository.save(request);

        return convertToDTO(savedRequest);
    }
    
    private ExchangeRequestDTO convertToDTO(ExchangeRequest request) {

        ExchangeRequestDTO dto = new ExchangeRequestDTO();

        dto.setId(request.getId());

        dto.setSenderName(request.getSender().getName());

        dto.setReceiverName(request.getReceiver().getName());

        dto.setOfferedSkill(request.getOfferedSkill().getSkillName());

        dto.setRequestedSkill(request.getRequestedSkill().getSkillName());

        dto.setStatus(request.getStatus());

        dto.setCreatedAt(request.getCreatedAt());

        return dto;
    }
    
    

}

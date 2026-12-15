
package com.skillswap.services;

import java.util.List;
import com.skillswap.dto.ExchangeRequestDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillswap.entities.ExchangeRequest;
import com.skillswap.entities.RequestStatus;
import com.skillswap.entities.User;
import com.skillswap.repositories.ExchangeRequestRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ExchangeRequestService {

    private final ExchangeRequestRepository exchangeRequestRepository;
    
    @Transactional
    public ExchangeRequestDTO sendRequest(ExchangeRequest request) {

        boolean exists = requestAlreadyExists(
                request.getSender(),
                request.getReceiver(),
                RequestStatus.PENDING
        );

        if (exists) {
            throw new RuntimeException(
                    "A pending request already exists between these users");
        }

        request.setStatus(RequestStatus.PENDING);

        ExchangeRequest savedRequest =
                exchangeRequestRepository.save(request);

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

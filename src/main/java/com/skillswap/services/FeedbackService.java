package com.skillswap.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillswap.repositories.FeedbackRepository;
import com.skillswap.coustom.exception.ResourceNotFoundException;
import com.skillswap.dto.FeedbackCreateDTO;
import com.skillswap.dto.FeedbackDTO;
import com.skillswap.entities.ExchangeRequest;
import com.skillswap.entities.Feedback;
import com.skillswap.entities.RequestStatus;
import com.skillswap.entities.User;
import com.skillswap.repositories.ExchangeRequestRepository;
import com.skillswap.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ExchangeRequestRepository exchangeRequestRepository;
    private final UserRepository userRepository;
    
    
    public FeedbackDTO submitFeedback(FeedbackCreateDTO dto, User reviewer) {

        //  Find exchange request
        ExchangeRequest request = exchangeRequestRepository
                .findById(dto.getExchangeRequestId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Exchange request not found"));

        //  Check whether request is accepted
        if (request.getStatus() != RequestStatus.ACCEPTED) {
            throw new IllegalArgumentException(
                    "Feedback can only be submitted for accepted requests");
        }

        //  Identify the reviewee
        User reviewee;

        if (request.getSender().getId().equals(reviewer.getId())) {
            reviewee = request.getReceiver();
        } else if (request.getReceiver().getId().equals(reviewer.getId())) {
            reviewee = request.getSender();
        } else {
            throw new IllegalArgumentException(
                    "You are not part of this exchange request");
        }

        //  Prevent duplicate feedback
        boolean alreadySubmitted = feedbackRepository
                .existsByExchangeRequestAndReviewer(request, reviewer);

        if (alreadySubmitted) {
            throw new IllegalArgumentException(
                    "You have already submitted feedback for this exchange");
        }

        //  Create feedback
        Feedback feedback = new Feedback();

        feedback.setExchangeRequest(request);
        feedback.setReviewer(reviewer);
        feedback.setReviewee(reviewee);
        feedback.setRating(dto.getRating());
        feedback.setComment(dto.getComment());

        // 6. Save feedback
        Feedback savedFeedback = feedbackRepository.save(feedback);

        //  Convert to DTO
        return convertToDTO(savedFeedback);
    }
    
    private FeedbackDTO convertToDTO(Feedback feedback) {

        FeedbackDTO dto = new FeedbackDTO();

        dto.setId(feedback.getId());

        dto.setExchangeRequestId(
                feedback.getExchangeRequest().getId());

        dto.setReviewerName(
                feedback.getReviewer().getName());

        dto.setRevieweeName(
                feedback.getReviewee().getName());

        dto.setRating(feedback.getRating());

        dto.setComment(feedback.getComment());

        dto.setCreatedAt(feedback.getCreatedAt());

        return dto;
    }
    
    @Transactional(readOnly = true)
    public List<FeedbackDTO> getReceivedFeedback(User reviewee) {

        return feedbackRepository.findByReviewee(reviewee)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FeedbackDTO> getSubmittedFeedback(User reviewer) {

        return feedbackRepository.findByReviewer(reviewer)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
    
    
    @Transactional(readOnly = true)
    public Double getAverageRating(User reviewee) {

        List<Feedback> feedbackList =
                feedbackRepository.findByReviewee(reviewee);

        if (feedbackList.isEmpty()) {
            return 0.0;
        }

        return feedbackList.stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);
    }

}
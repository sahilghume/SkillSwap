package com.skillswap.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillswap.entities.Feedback;
import com.skillswap.entities.User;
import com.skillswap.entities.ExchangeRequest;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // Get feedback received by a user
    List<Feedback> findByReviewee(User reviewee);

    // Get feedback submitted by a user
    List<Feedback> findByReviewer(User reviewer);

    // Check whether feedback already exists
    boolean existsByExchangeRequestAndReviewer(
            ExchangeRequest exchangeRequest,
            User reviewer
    );
}
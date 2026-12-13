package com.skillswap.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillswap.entities.Feedback;
import com.skillswap.entities.User;
import com.skillswap.entities.LearningSession;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByReviewer(User reviewer);

    List<Feedback> findByReviewee(User reviewee);

    List<Feedback> findBySession(LearningSession session);

    boolean existsBySessionAndReviewer(
            LearningSession session,
            User reviewer
    );
}
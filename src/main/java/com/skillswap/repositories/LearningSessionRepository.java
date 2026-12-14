package com.skillswap.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillswap.entities.LearningSession;
import com.skillswap.entities.ExchangeRequest;
import com.skillswap.entities.SessionStatus;

import java.util.List;

@Repository
public interface LearningSessionRepository
        extends JpaRepository<LearningSession, Long> {

    List<LearningSession> findByExchangeRequest(
            ExchangeRequest exchangeRequest
    );

    List<LearningSession> findByStatus(SessionStatus status);

}

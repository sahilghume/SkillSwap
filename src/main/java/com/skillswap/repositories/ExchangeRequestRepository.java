package com.skillswap.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillswap.entities.ExchangeRequest;
import com.skillswap.entities.User;
import com.skillswap.entities.RequestStatus;

import java.util.List;

@Repository
public interface ExchangeRequestRepository
        extends JpaRepository<ExchangeRequest, Long> {

    List<ExchangeRequest> findBySender(User sender);

    List<ExchangeRequest> findByReceiver(User receiver);

    List<ExchangeRequest> findByReceiverAndStatus(
            User receiver,
            RequestStatus status
    );

    List<ExchangeRequest> findBySenderAndStatus(
            User sender,
            RequestStatus status
    );

    boolean existsBySenderAndReceiverAndStatus(
            User sender,
            User receiver,
            RequestStatus status
    );
}

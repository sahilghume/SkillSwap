package com.skillswap.dto;

import java.time.LocalDateTime;

import com.skillswap.entities.RequestStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExchangeRequestDTO {

    private Long id;

    private String senderName;

    private String receiverName;

    private String offeredSkill;

    private String requestedSkill;

    private RequestStatus status;

    private LocalDateTime createdAt;
}
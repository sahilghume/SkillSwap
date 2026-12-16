package com.skillswap.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeedbackDTO {

    private Long id;
    private Long exchangeRequestId;
    private String reviewerName;
    private String revieweeName;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
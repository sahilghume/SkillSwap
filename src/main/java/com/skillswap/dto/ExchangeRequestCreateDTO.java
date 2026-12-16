
package com.skillswap.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExchangeRequestCreateDTO {

    @NotNull(message = "Receiver ID is required")
    @Positive(message = "Receiver ID must be positive")
    private Long receiverId;

    @NotNull(message = "Offered skill ID is required")
    @Positive(message = "Offered skill ID must be positive")
    private Long offeredSkillId;

    @NotNull(message = "Requested skill ID is required")
    @Positive(message = "Requested skill ID must be positive")
    private Long requestedSkillId;
}

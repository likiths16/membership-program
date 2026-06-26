package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SubscribeRequest {
    @NotNull(message = "userId is required")
    private Long userId;

    @NotNull(message = "planId is required")
    private Long planId;

    @NotNull(message = "tierId is required")
    private Long tierId;

    private boolean autoRenew = true;
}

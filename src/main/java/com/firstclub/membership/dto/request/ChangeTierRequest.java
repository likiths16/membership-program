package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ChangeTierRequest {
    @NotNull(message = "tierId is required")
    private Long tierId;
}

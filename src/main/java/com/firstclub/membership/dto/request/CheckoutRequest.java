package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class CheckoutRequest {

    @NotNull(message = "userId is required")
    private Long userId;

    @NotNull(message = "orderAmount is required")
    @DecimalMin(value = "0.01", message = "orderAmount must be positive")
    private BigDecimal orderAmount;

    /** Optional — for future category-level discount rules. */
    private String category;
}

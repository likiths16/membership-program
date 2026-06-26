package com.firstclub.membership.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class CheckoutResponse {
    private Long userId;
    private String membershipTier;
    private BigDecimal originalAmount;
    private BigDecimal discountPercentage;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private boolean freeDelivery;
    private BigDecimal deliverySavings;
    private List<String> appliedBenefits;
    private String membershipStatus;
}

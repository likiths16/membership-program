package com.firstclub.membership.dto.response;

import com.firstclub.membership.enums.SubscriptionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class SubscriptionStatusResponse {
    private Long subscriptionId;
    private Long userId;
    private String userName;
    private MembershipPlanResponse plan;
    private MembershipTierResponse currentTier;
    private SubscriptionStatus status;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private long daysRemaining;
    private boolean autoRenew;
    private LocalDateTime cancelledAt;
    private List<TierBenefitResponse> activeBenefits;
}

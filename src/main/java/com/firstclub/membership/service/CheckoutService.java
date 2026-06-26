package com.firstclub.membership.service;

import com.firstclub.membership.dto.request.CheckoutRequest;
import com.firstclub.membership.dto.response.CheckoutResponse;
import com.firstclub.membership.entity.TierBenefit;
import com.firstclub.membership.entity.UserSubscription;
import com.firstclub.membership.enums.BenefitType;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.repository.UserSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CheckoutService {

    private static final BigDecimal STANDARD_DELIVERY_CHARGE = new BigDecimal("49.00");

    private final UserSubscriptionRepository subscriptionRepository;

    /**
     * Applies the user's active membership benefits to an order.
     * If the user has no active subscription the order proceeds at full price.
     */
    public CheckoutResponse applyBenefits(CheckoutRequest request) {
        Optional<UserSubscription> optSub = subscriptionRepository
                .findByUserIdAndStatus(request.getUserId(), SubscriptionStatus.ACTIVE);

        if (optSub.isEmpty()) {
            return noMembershipResponse(request);
        }

        UserSubscription sub = optSub.get();
        List<TierBenefit> activeBenefits = sub.getTier().getBenefits().stream()
                .filter(TierBenefit::isActive)
                .toList();

        BigDecimal discountPct = BigDecimal.ZERO;
        boolean freeDelivery = false;
        List<String> applied = new ArrayList<>();

        for (TierBenefit benefit : activeBenefits) {
            // Category-scoped benefits only apply when the request specifies a matching category
            if (benefit.getApplicableCategory() != null) {
                if (request.getCategory() == null
                        || !benefit.getApplicableCategory().equalsIgnoreCase(request.getCategory())) {
                    continue;
                }
            }

            switch (benefit.getBenefitType()) {
                case ORDER_DISCOUNT -> {
                    // Keep the highest discount if multiple tiers have discount rules
                    if (benefit.getValue().compareTo(discountPct) > 0) {
                        discountPct = benefit.getValue();
                    }
                    String scope = benefit.getApplicableCategory() != null
                            ? " on " + benefit.getApplicableCategory() : "";
                    applied.add("ORDER_DISCOUNT: " + discountPct.stripTrailingZeros().toPlainString() + "% off" + scope);
                }
                case FREE_DELIVERY -> {
                    freeDelivery = true;
                    applied.add("FREE_DELIVERY: ₹" + STANDARD_DELIVERY_CHARGE + " waived");
                }
                case EXCLUSIVE_DEALS -> applied.add("EXCLUSIVE_DEALS: flash sale prices applied");
                case PRIORITY_SUPPORT -> applied.add("PRIORITY_SUPPORT: priority queue active");
                case EARLY_ACCESS -> applied.add("EARLY_ACCESS: early-sale prices active");
            }
        }

        BigDecimal discountAmount = request.getOrderAmount()
                .multiply(discountPct)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal finalAmount = request.getOrderAmount().subtract(discountAmount);
        BigDecimal deliverySavings = freeDelivery ? STANDARD_DELIVERY_CHARGE : BigDecimal.ZERO;

        return CheckoutResponse.builder()
                .userId(request.getUserId())
                .membershipTier(sub.getTier().getName())
                .originalAmount(request.getOrderAmount())
                .discountPercentage(discountPct)
                .discountAmount(discountAmount)
                .finalAmount(finalAmount)
                .freeDelivery(freeDelivery)
                .deliverySavings(deliverySavings)
                .appliedBenefits(applied)
                .membershipStatus("ACTIVE — expires " + sub.getExpiryDate())
                .build();
    }

    private CheckoutResponse noMembershipResponse(CheckoutRequest request) {
        return CheckoutResponse.builder()
                .userId(request.getUserId())
                .membershipTier("NONE")
                .originalAmount(request.getOrderAmount())
                .discountPercentage(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .finalAmount(request.getOrderAmount())
                .freeDelivery(false)
                .deliverySavings(BigDecimal.ZERO)
                .appliedBenefits(List.of("No active membership — subscribe to unlock benefits"))
                .membershipStatus("NO_SUBSCRIPTION")
                .build();
    }
}

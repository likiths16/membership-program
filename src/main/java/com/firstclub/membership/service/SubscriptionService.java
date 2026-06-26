package com.firstclub.membership.service;

import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.MembershipTierResponse;
import com.firstclub.membership.dto.response.SubscriptionStatusResponse;
import com.firstclub.membership.dto.response.TierBenefitResponse;
import com.firstclub.membership.entity.*;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.exception.ConflictException;
import com.firstclub.membership.exception.InvalidSubscriptionStateException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.UserSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final UserSubscriptionRepository subscriptionRepository;
    private final MembershipTierRepository tierRepository;
    private final UserService userService;
    private final MembershipPlanService planService;
    private final MembershipTierService tierService;
    private final TierEvaluationService tierEvaluationService;

    @Transactional
    public SubscriptionStatusResponse subscribe(SubscribeRequest request) {
        if (subscriptionRepository.existsByUserIdAndStatus(request.getUserId(), SubscriptionStatus.ACTIVE)) {
            throw new ConflictException(
                    "User " + request.getUserId() + " already has an active subscription. Cancel it before subscribing again.");
        }

        User user = userService.findById(request.getUserId());
        MembershipPlan plan = planService.findById(request.getPlanId());
        MembershipTier tier = tierService.findById(request.getTierId());

        if (!plan.isActive()) throw new InvalidSubscriptionStateException("Plan is not active: " + plan.getName());
        if (!tier.isActive()) throw new InvalidSubscriptionStateException("Tier is not active: " + tier.getName());

        UserSubscription subscription = UserSubscription.builder()
                .user(user)
                .plan(plan)
                .tier(tier)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusDays(plan.getDurationDays()))
                .autoRenew(request.isAutoRenew())
                .build();

        return toResponse(subscriptionRepository.save(subscription));
    }

    @Transactional(readOnly = true)
    public SubscriptionStatusResponse getSubscriptionStatus(Long userId) {
        UserSubscription subscription = findActiveSubscription(userId);
        return toResponse(subscription);
    }

    /**
     * Changes the tier of an active subscription (upgrade or downgrade).
     *
     * Concurrent tier-change requests are handled via optimistic locking (@Version on
     * UserSubscription). If two requests arrive simultaneously, one will succeed and the
     * other will receive an ObjectOptimisticLockingFailureException, which is surfaced as
     * a 409 Conflict — the client is expected to retry with fresh state.
     */
    @Transactional
    public SubscriptionStatusResponse changeTier(Long userId, ChangeTierRequest request) {
        UserSubscription subscription = findActiveSubscription(userId);
        MembershipTier newTier = tierService.findById(request.getTierId());

        if (!newTier.isActive()) {
            throw new InvalidSubscriptionStateException("Target tier is not active: " + newTier.getName());
        }
        if (newTier.getId().equals(subscription.getTier().getId())) {
            throw new InvalidSubscriptionStateException("User is already on tier: " + newTier.getName());
        }

        String direction = newTier.getRank() > subscription.getTier().getRank() ? "Upgraded" : "Downgraded";
        return applyTierChange(subscription, newTier, direction);
    }

    @Transactional
    public SubscriptionStatusResponse upgradeTier(Long userId) {
        UserSubscription subscription = findActiveSubscription(userId);
        int currentRank = subscription.getTier().getRank();

        MembershipTier next = tierRepository.findByActiveTrueOrderByRankAsc().stream()
                .filter(t -> t.getRank() > currentRank)
                .findFirst()
                .orElseThrow(() -> new InvalidSubscriptionStateException(
                        "Already at the highest tier: " + subscription.getTier().getName()));

        return applyTierChange(subscription, next, "Upgraded");
    }

    @Transactional
    public SubscriptionStatusResponse downgradeTier(Long userId) {
        UserSubscription subscription = findActiveSubscription(userId);
        int currentRank = subscription.getTier().getRank();

        MembershipTier prev = tierRepository.findByActiveTrueOrderByRankDesc().stream()
                .filter(t -> t.getRank() < currentRank)
                .findFirst()
                .orElseThrow(() -> new InvalidSubscriptionStateException(
                        "Already at the lowest tier: " + subscription.getTier().getName()));

        return applyTierChange(subscription, prev, "Downgraded");
    }

    private SubscriptionStatusResponse applyTierChange(UserSubscription subscription, MembershipTier newTier, String direction) {
        try {
            log.info("{} userId={} from tier {} to {}", direction,
                    subscription.getUser().getId(), subscription.getTier().getName(), newTier.getName());
            subscription.setTier(newTier);
            return toResponse(subscriptionRepository.save(subscription));
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ConflictException("Subscription was concurrently modified — please retry with updated state.");
        }
    }

    @Transactional
    public SubscriptionStatusResponse cancelSubscription(Long userId) {
        UserSubscription subscription = findActiveSubscription(userId);
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(LocalDateTime.now());
        return toResponse(subscriptionRepository.save(subscription));
    }

    /**
     * Evaluates which tier the user currently qualifies for based on purchase criteria
     * and updates the subscription if the eligible tier differs from the current one.
     */
    @Transactional
    public SubscriptionStatusResponse evaluateTier(Long userId) {
        UserSubscription subscription = findActiveSubscription(userId);
        MembershipTier eligible = tierEvaluationService.evaluateEligibleTier(subscription.getUser());

        if (!eligible.getId().equals(subscription.getTier().getId())) {
            log.info("Auto-evaluation: userId={} tier {} -> {}",
                    userId, subscription.getTier().getName(), eligible.getName());
            subscription.setTier(eligible);
            subscriptionRepository.save(subscription);
        }
        return toResponse(subscription);
    }

    /**
     * Scheduled job (daily at 1am): expires or auto-renews subscriptions whose expiry date has passed.
     * Auto-renew resets the expiry date forward by the plan's duration, keeping the tier unchanged.
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void expireOrRenewSubscriptions() {
        List<UserSubscription> due = subscriptionRepository.findExpiredActiveSubscriptions(LocalDate.now());
        if (due.isEmpty()) return;

        int renewed = 0, expired = 0;
        for (UserSubscription s : due) {
            if (s.isAutoRenew()) {
                s.setStartDate(s.getExpiryDate());
                s.setExpiryDate(s.getExpiryDate().plusDays(s.getPlan().getDurationDays()));
                log.info("Auto-renewed subscription {} for userId={} until {}", s.getId(), s.getUser().getId(), s.getExpiryDate());
                renewed++;
            } else {
                s.setStatus(SubscriptionStatus.EXPIRED);
                expired++;
            }
            subscriptionRepository.save(s);
        }
        log.info("Subscription lifecycle: renewed={}, expired={}", renewed, expired);
    }

    private UserSubscription findActiveSubscription(Long userId) {
        return subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active subscription found for user: " + userId));
    }

    private SubscriptionStatusResponse toResponse(UserSubscription sub) {
        long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), sub.getExpiryDate());

        List<TierBenefitResponse> benefits = sub.getTier().getBenefits().stream()
                .filter(TierBenefit::isActive)
                .map(b -> TierBenefitResponse.builder()
                        .id(b.getId())
                        .benefitType(b.getBenefitType())
                        .value(b.getValue())
                        .description(b.getDescription())
                        .applicableCategory(b.getApplicableCategory())
                        .build())
                .toList();

        MembershipTierResponse tierResponse = MembershipTierResponse.builder()
                .id(sub.getTier().getId())
                .name(sub.getTier().getName())
                .tierType(sub.getTier().getTierType())
                .description(sub.getTier().getDescription())
                .rank(sub.getTier().getRank())
                .benefits(benefits)
                .build();

        return SubscriptionStatusResponse.builder()
                .subscriptionId(sub.getId())
                .userId(sub.getUser().getId())
                .userName(sub.getUser().getName())
                .plan(planService.toResponse(sub.getPlan()))
                .currentTier(tierResponse)
                .status(sub.getStatus())
                .startDate(sub.getStartDate())
                .expiryDate(sub.getExpiryDate())
                .daysRemaining(Math.max(0, daysRemaining))
                .autoRenew(sub.isAutoRenew())
                .cancelledAt(sub.getCancelledAt())
                .activeBenefits(benefits)
                .build();
    }
}

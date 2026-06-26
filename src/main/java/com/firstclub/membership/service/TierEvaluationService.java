package com.firstclub.membership.service;

import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.entity.UserSubscription;
import com.firstclub.membership.enums.CriteriaType;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.UserSubscriptionRepository;
import com.firstclub.membership.strategy.CohortCriteriaStrategy;
import com.firstclub.membership.strategy.OrderCountCriteriaStrategy;
import com.firstclub.membership.strategy.OrderValueCriteriaStrategy;
import com.firstclub.membership.strategy.TierCriteriaStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class TierEvaluationService {

    private final Map<CriteriaType, TierCriteriaStrategy> strategyMap;
    private final MembershipTierRepository tierRepository;
    private final UserSubscriptionRepository subscriptionRepository;

    public TierEvaluationService(
            OrderCountCriteriaStrategy orderCountStrategy,
            OrderValueCriteriaStrategy orderValueStrategy,
            CohortCriteriaStrategy cohortStrategy,
            MembershipTierRepository tierRepository,
            UserSubscriptionRepository subscriptionRepository) {

        this.tierRepository = tierRepository;
        this.subscriptionRepository = subscriptionRepository;

        strategyMap = new EnumMap<>(CriteriaType.class);
        strategyMap.put(CriteriaType.MIN_ORDER_COUNT, orderCountStrategy);
        strategyMap.put(CriteriaType.MIN_ORDER_VALUE, orderValueStrategy);
        strategyMap.put(CriteriaType.USER_COHORT, cohortStrategy);
    }

    /**
     * Evaluates and returns the highest tier a user qualifies for.
     * Tiers are checked from highest rank downward; the first match wins.
     * A tier with no criteria configured is always considered a match (acts as default/floor).
     */
    public MembershipTier evaluateEligibleTier(User user) {
        List<MembershipTier> tiersHighToLow = tierRepository.findByActiveTrueOrderByRankDesc();

        for (MembershipTier tier : tiersHighToLow) {
            List<TierCriteria> criteria = tier.getCriteria();
            if (criteria.isEmpty() || meetsAnyCriteria(user, criteria)) {
                return tier;
            }
        }

        return tiersHighToLow.get(tiersHighToLow.size() - 1);
    }

    private boolean meetsAnyCriteria(User user, List<TierCriteria> criteria) {
        return criteria.stream().anyMatch(c -> {
            TierCriteriaStrategy strategy = strategyMap.get(c.getCriteriaType());
            return strategy != null && strategy.evaluate(user, c);
        });
    }

    /**
     * Scheduled job: runs every hour to auto-promote or auto-demote subscription tiers
     * based on current purchase behavior.
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void autoEvaluateAllTiers() {
        log.info("Running scheduled tier evaluation at {}", LocalDateTime.now());
        List<UserSubscription> active = subscriptionRepository.findByStatus(SubscriptionStatus.ACTIVE);

        int upgraded = 0, downgraded = 0;
        for (UserSubscription subscription : active) {
            MembershipTier eligible = evaluateEligibleTier(subscription.getUser());
            if (!eligible.getId().equals(subscription.getTier().getId())) {
                int oldRank = subscription.getTier().getRank();
                subscription.setTier(eligible);
                subscriptionRepository.save(subscription);
                if (eligible.getRank() > oldRank) upgraded++;
                else downgraded++;
            }
        }
        log.info("Tier evaluation complete — upgraded: {}, downgraded: {}", upgraded, downgraded);
    }
}

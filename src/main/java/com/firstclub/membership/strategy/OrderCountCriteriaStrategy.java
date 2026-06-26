package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class OrderCountCriteriaStrategy implements TierCriteriaStrategy {

    private final OrderRepository orderRepository;

    @Override
    public boolean evaluate(User user, TierCriteria criteria) {
        int periodDays = criteria.getPeriodDays() != null ? criteria.getPeriodDays() : 30;
        LocalDateTime since = LocalDateTime.now().minusDays(periodDays);
        long orderCount = orderRepository.countCompletedOrdersSince(user.getId(), since);
        return criteria.getThreshold() != null && orderCount >= criteria.getThreshold().longValue();
    }
}

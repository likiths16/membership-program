package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class OrderValueCriteriaStrategy implements TierCriteriaStrategy {

    private final OrderRepository orderRepository;

    @Override
    public boolean evaluate(User user, TierCriteria criteria) {
        int periodDays = criteria.getPeriodDays() != null ? criteria.getPeriodDays() : 30;
        LocalDateTime since = LocalDateTime.now().minusDays(periodDays);
        BigDecimal totalValue = orderRepository.sumCompletedOrderValueSince(user.getId(), since);
        return criteria.getThreshold() != null && totalValue.compareTo(criteria.getThreshold()) >= 0;
    }
}

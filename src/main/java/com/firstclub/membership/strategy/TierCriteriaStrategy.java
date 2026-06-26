package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.entity.User;

/**
 * Strategy contract for evaluating whether a user satisfies a single tier criterion.
 * Each implementation handles one CriteriaType, making it trivial to add new criteria
 * without touching existing code (Open/Closed Principle).
 */
public interface TierCriteriaStrategy {
    boolean evaluate(User user, TierCriteria criteria);
}

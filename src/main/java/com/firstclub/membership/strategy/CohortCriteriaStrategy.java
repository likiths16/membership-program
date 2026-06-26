package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.entity.User;
import org.springframework.stereotype.Component;

@Component
public class CohortCriteriaStrategy implements TierCriteriaStrategy {

    @Override
    public boolean evaluate(User user, TierCriteria criteria) {
        if (criteria.getCohortName() == null || user.getCohort() == null) {
            return false;
        }
        return criteria.getCohortName().equalsIgnoreCase(user.getCohort());
    }
}

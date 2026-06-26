package com.firstclub.membership.entity;

import com.firstclub.membership.enums.CriteriaType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tier_criteria")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TierCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriteriaType criteriaType;

    /**
     * Threshold for MIN_ORDER_COUNT (number of orders) or MIN_ORDER_VALUE (rupee amount).
     * Unused for USER_COHORT criteria.
     */
    @Column(precision = 12, scale = 2)
    private BigDecimal threshold;

    /**
     * Look-back window in days for order-based criteria.
     */
    @Column
    private Integer periodDays;

    /**
     * Required cohort label for USER_COHORT criteria (e.g. "PREMIUM_SHOPPER").
     */
    @Column
    private String cohortName;
}

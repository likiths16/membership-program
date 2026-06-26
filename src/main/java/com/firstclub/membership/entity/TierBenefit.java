package com.firstclub.membership.entity;

import com.firstclub.membership.enums.BenefitType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tier_benefits")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TierBenefit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BenefitType benefitType;

    /**
     * Numeric value for the benefit:
     * - ORDER_DISCOUNT / FREE_DELIVERY: percentage (0-100)
     * - Boolean flags (EXCLUSIVE_DEALS, PRIORITY_SUPPORT, EARLY_ACCESS): 1 = enabled
     */
    @Column(name = "benefit_value", nullable = false, precision = 5, scale = 2)
    private BigDecimal value;

    @Column(length = 300)
    private String description;

    /**
     * When set, this benefit applies only to orders in this category (e.g. "ELECTRONICS", "FASHION").
     * Null means the benefit applies to all orders globally.
     */
    @Column(length = 100)
    private String applicableCategory;

    @Column(nullable = false)
    private boolean active;
}

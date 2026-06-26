package com.firstclub.membership.config;

import com.firstclub.membership.entity.*;
import com.firstclub.membership.enums.*;
import com.firstclub.membership.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds the in-memory H2 database with plans, tiers, benefits, criteria, and demo users/orders.
 * All seed data is designed to demonstrate every API immediately after startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final TierBenefitRepository benefitRepository;
    private final TierCriteriaRepository criteriaRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public void run(String... args) {
        seedPlans();
        List<MembershipTier> tiers = seedTiers();
        seedDemoUsersAndOrders(tiers);
        log.info("=== Seed data loaded. Ready for demo at http://localhost:8080 ===");
        log.info("H2 Console: http://localhost:8080/h2-console  (JDBC URL: jdbc:h2:mem:membershipdb)");
    }

    private void seedPlans() {
        planRepository.saveAll(List.of(
                MembershipPlan.builder()
                        .name("Monthly Plan").planType(PlanType.MONTHLY)
                        .price(new BigDecimal("199.00")).durationDays(30)
                        .description("Flexible monthly membership — renews every 30 days.")
                        .active(true).build(),

                MembershipPlan.builder()
                        .name("Quarterly Plan").planType(PlanType.QUARTERLY)
                        .price(new BigDecimal("499.00")).durationDays(90)
                        .description("3-month membership with 16% savings over monthly.")
                        .active(true).build(),

                MembershipPlan.builder()
                        .name("Yearly Plan").planType(PlanType.YEARLY)
                        .price(new BigDecimal("1499.00")).durationDays(365)
                        .description("Best value — annual membership with 37% savings.")
                        .active(true).build()
        ));
        log.info("Seeded 3 membership plans");
    }

    private List<MembershipTier> seedTiers() {
        // --- SILVER ---
        MembershipTier silver = tierRepository.save(MembershipTier.builder()
                .name("Silver").tierType(TierType.SILVER).rank(1).active(true)
                .description("Entry-level tier with essential perks.")
                .build());

        benefitRepository.saveAll(List.of(
                benefit(silver, BenefitType.ORDER_DISCOUNT, "5",
                        "5% discount on every order", null),
                benefit(silver, BenefitType.FREE_DELIVERY, "100",
                        "Free delivery on orders above ₹500", null)
        ));

        criteriaRepository.saveAll(List.of(
                countCriteria(silver, 3, 30),
                valueCriteria(silver, "1000", 30)
        ));

        // --- GOLD ---
        MembershipTier gold = tierRepository.save(MembershipTier.builder()
                .name("Gold").tierType(TierType.GOLD).rank(2).active(true)
                .description("Mid-tier with enhanced discounts and exclusive access.")
                .build());

        benefitRepository.saveAll(List.of(
                benefit(gold, BenefitType.ORDER_DISCOUNT, "10",
                        "10% discount on every order", null),
                benefit(gold, BenefitType.FREE_DELIVERY, "100",
                        "Free delivery on all orders", null),
                benefit(gold, BenefitType.EXCLUSIVE_DEALS, "1",
                        "Access to Gold-exclusive flash sales", null)
        ));

        criteriaRepository.saveAll(List.of(
                countCriteria(gold, 10, 30),
                valueCriteria(gold, "5000", 30)
        ));

        // --- PLATINUM ---
        MembershipTier platinum = tierRepository.save(MembershipTier.builder()
                .name("Platinum").tierType(TierType.PLATINUM).rank(3).active(true)
                .description("Premium tier with maximum perks and priority support.")
                .build());

        benefitRepository.saveAll(List.of(
                benefit(platinum, BenefitType.ORDER_DISCOUNT, "20",
                        "20% discount on every order", null),
                benefit(platinum, BenefitType.ORDER_DISCOUNT, "30",
                        "30% discount on ELECTRONICS category orders", "ELECTRONICS"),
                benefit(platinum, BenefitType.FREE_DELIVERY, "100",
                        "Free delivery on all orders", null),
                benefit(platinum, BenefitType.EXCLUSIVE_DEALS, "1",
                        "Access to Platinum-exclusive flash sales and pre-launches", null),
                benefit(platinum, BenefitType.PRIORITY_SUPPORT, "1",
                        "24/7 priority customer support", null),
                benefit(platinum, BenefitType.EARLY_ACCESS, "1",
                        "Early access to new products and sale events", null)
        ));

        criteriaRepository.saveAll(List.of(
                countCriteria(platinum, 20, 30),
                valueCriteria(platinum, "15000", 30),
                cohortCriteria(platinum, "PREMIUM_SHOPPER")
        ));

        log.info("Seeded 3 tiers (Silver/Gold/Platinum) with benefits and criteria");
        return List.of(silver, gold, platinum);
    }

    private void seedDemoUsersAndOrders(List<MembershipTier> tiers) {
        // User 1 — regular user, has 5 orders worth ₹3500 → qualifies for Silver
        User user1 = userRepository.save(User.builder()
                .name("Arjun Sharma").email("arjun@demo.com").cohort("REGULAR").build());

        for (int i = 0; i < 5; i++) {
            orderRepository.save(Order.builder()
                    .user(user1).totalAmount(new BigDecimal("700.00"))
                    .orderDate(LocalDateTime.now().minusDays(i + 1)).status("COMPLETED").build());
        }

        // User 2 — premium cohort, qualifies for Platinum immediately via cohort criteria
        User user2 = userRepository.save(User.builder()
                .name("Priya Nair").email("priya@demo.com").cohort("PREMIUM_SHOPPER").build());

        // User 3 — power buyer, 15 orders worth ₹12000 → qualifies for Gold
        User user3 = userRepository.save(User.builder()
                .name("Rohan Mehta").email("rohan@demo.com").cohort("REGULAR").build());

        for (int i = 0; i < 15; i++) {
            orderRepository.save(Order.builder()
                    .user(user3).totalAmount(new BigDecimal("800.00"))
                    .orderDate(LocalDateTime.now().minusDays(i)).status("COMPLETED").build());
        }

        log.info("Seeded 3 demo users (arjun@demo.com, priya@demo.com, rohan@demo.com)");
        log.info("Demo user IDs: arjun=1, priya=2, rohan=3  |  Plan IDs: Monthly=1, Quarterly=2, Yearly=3  |  Tier IDs: Silver=1, Gold=2, Platinum=3");
    }

    private TierBenefit benefit(MembershipTier tier, BenefitType type, String value, String desc, String category) {
        return TierBenefit.builder()
                .tier(tier).benefitType(type)
                .value(new BigDecimal(value))
                .description(desc)
                .applicableCategory(category)
                .active(true).build();
    }

    private TierCriteria countCriteria(MembershipTier tier, int count, int days) {
        return TierCriteria.builder()
                .tier(tier).criteriaType(CriteriaType.MIN_ORDER_COUNT)
                .threshold(new BigDecimal(count)).periodDays(days).build();
    }

    private TierCriteria valueCriteria(MembershipTier tier, String amount, int days) {
        return TierCriteria.builder()
                .tier(tier).criteriaType(CriteriaType.MIN_ORDER_VALUE)
                .threshold(new BigDecimal(amount)).periodDays(days).build();
    }

    private TierCriteria cohortCriteria(MembershipTier tier, String cohort) {
        return TierCriteria.builder()
                .tier(tier).criteriaType(CriteriaType.USER_COHORT)
                .cohortName(cohort).build();
    }
}

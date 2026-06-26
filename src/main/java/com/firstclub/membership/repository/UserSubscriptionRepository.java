package com.firstclub.membership.repository;

import com.firstclub.membership.entity.UserSubscription;
import com.firstclub.membership.enums.SubscriptionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {

    Optional<UserSubscription> findByUserIdAndStatus(Long userId, SubscriptionStatus status);

    List<UserSubscription> findByStatus(SubscriptionStatus status);

    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT s FROM UserSubscription s WHERE s.user.id = :userId AND s.status = 'ACTIVE'")
    Optional<UserSubscription> findActiveSubscriptionWithLock(@Param("userId") Long userId);

    @Query("SELECT s FROM UserSubscription s WHERE s.status = 'ACTIVE' AND s.expiryDate < :today")
    List<UserSubscription> findExpiredActiveSubscriptions(@Param("today") LocalDate today);

    boolean existsByUserIdAndStatus(Long userId, SubscriptionStatus status);
}

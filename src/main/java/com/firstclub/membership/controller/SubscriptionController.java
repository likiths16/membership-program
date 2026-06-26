package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.SubscriptionStatusResponse;
import com.firstclub.membership.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    /**
     * Subscribe a user to a plan + tier.
     * POST /api/v1/subscriptions
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SubscriptionStatusResponse>> subscribe(
            @Valid @RequestBody SubscribeRequest request) {
        SubscriptionStatusResponse response = subscriptionService.subscribe(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Subscription created successfully", response));
    }

    /**
     * Get current subscription status and active benefits for a user.
     * GET /api/v1/subscriptions/{userId}
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<SubscriptionStatusResponse>> getStatus(@PathVariable Long userId) {
        return ResponseEntity.ok(
                ApiResponse.success("Subscription status retrieved", subscriptionService.getSubscriptionStatus(userId)));
    }

    /**
     * Change to a specific tier (upgrade or downgrade).
     * PUT /api/v1/subscriptions/{userId}/tier
     */
    @PutMapping("/{userId}/tier")
    public ResponseEntity<ApiResponse<SubscriptionStatusResponse>> changeTier(
            @PathVariable Long userId,
            @Valid @RequestBody ChangeTierRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Tier changed successfully", subscriptionService.changeTier(userId, request)));
    }

    /**
     * Upgrade to the next higher tier.
     * PUT /api/v1/subscriptions/{userId}/upgrade
     */
    @PutMapping("/{userId}/upgrade")
    public ResponseEntity<ApiResponse<SubscriptionStatusResponse>> upgradeTier(@PathVariable Long userId) {
        return ResponseEntity.ok(
                ApiResponse.success("Tier upgraded successfully", subscriptionService.upgradeTier(userId)));
    }

    /**
     * Downgrade to the next lower tier.
     * PUT /api/v1/subscriptions/{userId}/downgrade
     */
    @PutMapping("/{userId}/downgrade")
    public ResponseEntity<ApiResponse<SubscriptionStatusResponse>> downgradeTier(@PathVariable Long userId) {
        return ResponseEntity.ok(
                ApiResponse.success("Tier downgraded successfully", subscriptionService.downgradeTier(userId)));
    }

    /**
     * Cancel the active subscription.
     * DELETE /api/v1/subscriptions/{userId}
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<SubscriptionStatusResponse>> cancel(@PathVariable Long userId) {
        return ResponseEntity.ok(
                ApiResponse.success("Subscription cancelled", subscriptionService.cancelSubscription(userId)));
    }

    /**
     * Trigger on-demand tier re-evaluation based on purchase history.
     * POST /api/v1/subscriptions/{userId}/evaluate-tier
     */
    @PostMapping("/{userId}/evaluate-tier")
    public ResponseEntity<ApiResponse<SubscriptionStatusResponse>> evaluateTier(@PathVariable Long userId) {
        return ResponseEntity.ok(
                ApiResponse.success("Tier evaluated", subscriptionService.evaluateTier(userId)));
    }
}

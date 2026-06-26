package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.CheckoutRequest;
import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.CheckoutResponse;
import com.firstclub.membership.service.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    /**
     * Applies the user's active membership benefits to a checkout order.
     * Returns the discounted price, free-delivery flag, and a breakdown of
     * every benefit that was applied — demonstrating the shopping journey integration.
     *
     * POST /api/v1/checkout/apply-benefits
     */
    @PostMapping("/apply-benefits")
    public ResponseEntity<ApiResponse<CheckoutResponse>> applyBenefits(
            @Valid @RequestBody CheckoutRequest request) {
        CheckoutResponse response = checkoutService.applyBenefits(request);
        return ResponseEntity.ok(ApiResponse.success("Benefits applied to checkout", response));
    }
}

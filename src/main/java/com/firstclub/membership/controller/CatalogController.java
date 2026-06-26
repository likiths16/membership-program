package com.firstclub.membership.controller;

import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.CatalogResponse;
import com.firstclub.membership.service.MembershipPlanService;
import com.firstclub.membership.service.MembershipTierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final MembershipPlanService planService;
    private final MembershipTierService tierService;

    /**
     * Single endpoint for the "Choose your plan + tier" selection screen.
     * Returns all active plans and tiers together so the frontend can
     * render the full subscription matrix in one API call.
     *
     * GET /api/v1/catalog
     */
    @GetMapping
    public ResponseEntity<ApiResponse<CatalogResponse>> getCatalog() {
        CatalogResponse catalog = CatalogResponse.builder()
                .plans(planService.getAllActivePlans())
                .tiers(tierService.getAllActiveTiers())
                .note("Pick any Plan + Tier combination to subscribe")
                .build();
        return ResponseEntity.ok(ApiResponse.success("Membership catalog retrieved", catalog));
    }
}

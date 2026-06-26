package com.firstclub.membership.controller;

import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.MembershipTierResponse;
import com.firstclub.membership.service.MembershipTierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tiers")
@RequiredArgsConstructor
public class MembershipTierController {

    private final MembershipTierService tierService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MembershipTierResponse>>> getAllTiers() {
        List<MembershipTierResponse> tiers = tierService.getAllActiveTiers();
        return ResponseEntity.ok(ApiResponse.success("Membership tiers retrieved", tiers));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipTierResponse>> getTierById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Tier retrieved", tierService.getTierById(id)));
    }
}

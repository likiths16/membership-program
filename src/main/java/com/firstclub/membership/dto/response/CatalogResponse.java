package com.firstclub.membership.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CatalogResponse {
    private List<MembershipPlanResponse> plans;
    private List<MembershipTierResponse> tiers;
    private String note;
}

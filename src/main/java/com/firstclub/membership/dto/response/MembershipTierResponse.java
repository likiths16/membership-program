package com.firstclub.membership.dto.response;

import com.firstclub.membership.enums.TierType;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class MembershipTierResponse {
    private Long id;
    private String name;
    private TierType tierType;
    private String description;
    private int rank;
    private List<TierBenefitResponse> benefits;
}

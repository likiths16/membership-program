package com.firstclub.membership.service;

import com.firstclub.membership.dto.response.MembershipTierResponse;
import com.firstclub.membership.dto.response.TierBenefitResponse;
import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.entity.TierBenefit;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.MembershipTierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MembershipTierService {

    private final MembershipTierRepository tierRepository;

    public List<MembershipTierResponse> getAllActiveTiers() {
        return tierRepository.findByActiveTrueOrderByRankAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public MembershipTierResponse getTierById(Long id) {
        return toResponse(findById(id));
    }

    public MembershipTier findById(Long id) {
        return tierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membership tier not found: " + id));
    }

    public MembershipTierResponse toResponse(MembershipTier tier) {
        List<TierBenefitResponse> benefits = tier.getBenefits().stream()
                .filter(TierBenefit::isActive)
                .map(b -> TierBenefitResponse.builder()
                        .id(b.getId())
                        .benefitType(b.getBenefitType())
                        .value(b.getValue())
                        .description(b.getDescription())
                        .applicableCategory(b.getApplicableCategory())
                        .build())
                .toList();

        return MembershipTierResponse.builder()
                .id(tier.getId())
                .name(tier.getName())
                .tierType(tier.getTierType())
                .description(tier.getDescription())
                .rank(tier.getRank())
                .benefits(benefits)
                .build();
    }
}

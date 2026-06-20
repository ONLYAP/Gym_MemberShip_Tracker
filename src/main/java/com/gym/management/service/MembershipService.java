package com.gym.management.service;

import com.gym.management.dto.RenewalDTO;
import com.gym.management.exception.ResourceNotFoundException;
import com.gym.management.model.Member;
import com.gym.management.model.Membership;
import com.gym.management.model.MembershipPlan;
import com.gym.management.repository.MemberRepository;
import com.gym.management.repository.MembershipPlanRepository;
import com.gym.management.repository.MembershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final ReminderService reminderService;

    public Membership renewMembership(RenewalDTO renewalDTO) {
        Member member = memberRepository.findById(renewalDTO.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));

        MembershipPlan plan = planRepository.findById(renewalDTO.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));

        // Expire existing active membership
        Optional<Membership> existingMembership = membershipRepository
                .findFirstByMemberMemberIdAndStatusOrderByEndDateDesc(renewalDTO.getMemberId(), Membership.MembershipStatus.ACTIVE);
        
        if (existingMembership.isPresent()) {
            Membership expired = existingMembership.get();
            expired.setStatus(Membership.MembershipStatus.EXPIRED);
            membershipRepository.save(expired);
        }

        // Create new membership
        Membership newMembership = Membership.builder()
                .member(member)
                .plan(plan)
                .startDate(renewalDTO.getStartDate() != null ? renewalDTO.getStartDate() : LocalDate.now())
                .endDate(renewalDTO.getEndDate() != null ? renewalDTO.getEndDate() : LocalDate.now().plusDays(plan.getDurationDays()))
                .amountPaid(renewalDTO.getAmountPaid())
                .paymentMethod(Membership.PaymentMethod.valueOf(renewalDTO.getPaymentMethod()))
                .status(Membership.MembershipStatus.ACTIVE)
                .build();

        Membership saved = membershipRepository.save(newMembership);

        // Update member status to ACTIVE
        member.setStatus(Member.MemberStatus.ACTIVE);
        memberRepository.save(member);

        return saved;
    }

    public List<Membership> getMembershipHistory(Long memberId) {
        return membershipRepository.findByMemberMemberIdOrderByCreatedAtDesc(memberId);
    }

    public Optional<Membership> getActiveMembership(Long memberId) {
        return membershipRepository.findFirstByMemberMemberIdAndStatusOrderByEndDateDesc(memberId, Membership.MembershipStatus.ACTIVE);
    }

    public List<Membership> getExpiringMemberships(int days) {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(days);
        return membershipRepository.findExpiringBetween(today, futureDate);
    }

    public BigDecimal getMonthlyRevenue() {
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = LocalDate.now().plusMonths(1).withDayOfMonth(1).atStartOfDay().minusSeconds(1);
        return membershipRepository.getRevenueForPeriod(startOfMonth, endOfMonth);
    }

    public void markExpiredMemberships() {
        List<Membership> expiredMemberships = membershipRepository.findExpiredButActive();
        
        for (Membership membership : expiredMemberships) {
            membership.setStatus(Membership.MembershipStatus.EXPIRED);
            membershipRepository.save(membership);

            // Check if member has any other active membership
            Optional<Membership> activeMemebership = membershipRepository
                    .findFirstByMemberMemberIdAndStatusOrderByEndDateDesc(
                            membership.getMember().getMemberId(), Membership.MembershipStatus.ACTIVE);
            
            if (activeMemebership.isEmpty()) {
                membership.getMember().setStatus(Member.MemberStatus.EXPIRED);
                memberRepository.save(membership.getMember());
            }
        }
    }

    public List<Object[]> getMonthlyRevenueData(int year) {
        return membershipRepository.getMonthlyRevenue(year);
    }

    public void saveMembership(Membership membership) {
        membershipRepository.save(membership);
    }

}

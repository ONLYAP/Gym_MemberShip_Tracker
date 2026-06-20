package com.gym.management.service;

import com.gym.management.dto.MemberDTO;
import com.gym.management.exception.DuplicateResourceException;
import com.gym.management.exception.ResourceNotFoundException;
import com.gym.management.model.Member;
import com.gym.management.model.Membership;
import com.gym.management.repository.MemberRepository;
import com.gym.management.repository.MembershipPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipService membershipService;

    public Member createMember(MemberDTO memberDTO) {
        if (memberRepository.findByEmail(memberDTO.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Email already exists");
        }

        Member member = Member.builder()
                .firstName(memberDTO.getFirstName())
                .lastName(memberDTO.getLastName())
                .email(memberDTO.getEmail())
                .phone(memberDTO.getPhone())
                .gender(Member.Gender.valueOf(memberDTO.getGender()))
                .dateOfBirth(memberDTO.getDateOfBirth())
                .address(memberDTO.getAddress())
                .emergencyContact(memberDTO.getEmergencyContact())
                .status(Member.MemberStatus.ACTIVE)
                .build();

        Member savedMember = memberRepository.save(member);

        if (memberDTO.getPlanId() != null) {
            var plan = planRepository.findById(memberDTO.getPlanId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));
            Membership membership = Membership.builder()
                    .member(savedMember)
                    .plan(plan)
                    .startDate(LocalDate.now())
                    .endDate(LocalDate.now().plusDays(plan.getDurationDays()))
                    .amountPaid(plan.getPrice())
                    .paymentMethod(Membership.PaymentMethod.valueOf(memberDTO.getPaymentMethod()))
                    .status(Membership.MembershipStatus.ACTIVE)
                    .build();
            membershipService.saveMembership(membership);
        }

        return savedMember;
    }

    public Member updateMember(Long id, MemberDTO memberDTO) {
        Member member = getMemberById(id);

        if (!member.getEmail().equals(memberDTO.getEmail()) && 
            memberRepository.findByEmail(memberDTO.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Email already exists");
        }

        member.setFirstName(memberDTO.getFirstName());
        member.setLastName(memberDTO.getLastName());
        member.setEmail(memberDTO.getEmail());
        member.setPhone(memberDTO.getPhone());
        member.setGender(Member.Gender.valueOf(memberDTO.getGender()));
        member.setDateOfBirth(memberDTO.getDateOfBirth());
        member.setAddress(memberDTO.getAddress());
        member.setEmergencyContact(memberDTO.getEmergencyContact());
        member.setPhotoUrl(memberDTO.getPhotoUrl());

        return memberRepository.save(member);
    }

    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }

    public Page<Member> getAllMembers(Pageable pageable) {
        return memberRepository.findAll(pageable);
    }

    public Page<Member> searchMembers(String keyword, String status, Pageable pageable) {
        if (keyword == null || keyword.isEmpty()) {
            if (status == null || status.isEmpty() || status.equals("ALL")) {
                return getAllMembers(pageable);
            } else {
                Member.MemberStatus memberStatus = Member.MemberStatus.valueOf(status);
                return memberRepository.findByStatus(memberStatus, pageable);
            }
        }

        if (status == null || status.isEmpty() || status.equals("ALL")) {
            return memberRepository.searchMembers(keyword, pageable);
        } else {
            Member.MemberStatus memberStatus = Member.MemberStatus.valueOf(status);
            return memberRepository.searchMembersByStatus(keyword, memberStatus, pageable);
        }
    }

    public void deleteMember(Long id) {
        Member member = getMemberById(id);
        memberRepository.delete(member);
    }

    public long getActiveCount() {
        return memberRepository.countByStatus(Member.MemberStatus.ACTIVE);
    }

    public List<Member> getRecentRegistrations() {
        return memberRepository.findTop5ByOrderByCreatedAtDesc();
    }

    public long countMembersRegisteredBetween(LocalDate startDate, LocalDate endDate) {
        return memberRepository.countByJoinDateBetween(startDate, endDate);
    }

}

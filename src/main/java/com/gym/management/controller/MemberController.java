package com.gym.management.controller;

import com.gym.management.dto.MemberDTO;
import com.gym.management.model.Member;
import com.gym.management.service.MemberService;
import com.gym.management.service.MembershipService;
import com.gym.management.service.MembershipPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final MembershipService membershipService;
    private final MembershipPlanService planService;

    @GetMapping
    public String listMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            Model model) {
        
        Page<Member> members = memberService.searchMembers(keyword, status, PageRequest.of(page, size));
        
        model.addAttribute("members", members);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("pageTitle", "Members");
        model.addAttribute("statuses", Member.MemberStatus.values());
        
        return "members-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("memberDTO", new MemberDTO());
        model.addAttribute("genders", Member.Gender.values());
        model.addAttribute("plans", planService.getActivePlans());
        model.addAttribute("pageTitle", "Add Member");
        model.addAttribute("isEdit", false);
        return "member-form";
    }

    @PostMapping("/add")
    public String addMember(
            @Valid @ModelAttribute("memberDTO") MemberDTO memberDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("genders", Member.Gender.values());
            model.addAttribute("plans", planService.getActivePlans());
            model.addAttribute("isEdit", false);
            return "member-form";
        }

        try {
            memberService.createMember(memberDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Member added successfully!");
            return "redirect:/members";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("genders", Member.Gender.values());
            model.addAttribute("plans", planService.getActivePlans());
            model.addAttribute("isEdit", false);
            return "member-form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Member member = memberService.getMemberById(id);
        
        MemberDTO memberDTO = MemberDTO.builder()
                .memberId(member.getMemberId())
                .firstName(member.getFirstName())
                .lastName(member.getLastName())
                .email(member.getEmail())
                .phone(member.getPhone())
                .gender(member.getGender().toString())
                .dateOfBirth(member.getDateOfBirth())
                .address(member.getAddress())
                .emergencyContact(member.getEmergencyContact())
                .photoUrl(member.getPhotoUrl())
                .status(member.getStatus().toString())
                .build();

        model.addAttribute("memberDTO", memberDTO);
        model.addAttribute("genders", Member.Gender.values());
        model.addAttribute("pageTitle", "Edit Member");
        model.addAttribute("isEdit", true);
        
        return "member-form";
    }

    @PostMapping("/edit/{id}")
    public String editMember(
            @PathVariable Long id,
            @Valid @ModelAttribute("memberDTO") MemberDTO memberDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("genders", Member.Gender.values());
            model.addAttribute("isEdit", true);
            return "member-form";
        }

        try {
            memberService.updateMember(id, memberDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Member updated successfully!");
            return "redirect:/members/" + id;
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("genders", Member.Gender.values());
            model.addAttribute("isEdit", true);
            return "member-form";
        }
    }

    @GetMapping("/{id}")
    public String viewProfile(@PathVariable Long id, Model model) {
        Member member = memberService.getMemberById(id);
        var activeMembership = membershipService.getActiveMembership(id);
        var membershipHistory = membershipService.getMembershipHistory(id);

        model.addAttribute("member", member);
        model.addAttribute("activeMembership", activeMembership.orElse(null));
        model.addAttribute("membershipHistory", membershipHistory);
        model.addAttribute("pageTitle", member.getFullName());
        
        return "member-profile";
    }

}

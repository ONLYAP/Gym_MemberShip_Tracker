package com.gym.management.controller;

import com.gym.management.dto.RenewalDTO;
import com.gym.management.model.MembershipPlan;
import com.gym.management.service.MemberService;
import com.gym.management.service.MembershipService;
import com.gym.management.service.MembershipPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/renew")
@RequiredArgsConstructor
public class RenewalController {

    private final MembershipService membershipService;
    private final MemberService memberService;
    private final MembershipPlanService planService;

    @GetMapping
    public String showRenewalForm(
            @RequestParam(required = false) Long memberId,
            Model model) {
        
        RenewalDTO renewalDTO = new RenewalDTO();
        if (memberId != null) {
            renewalDTO.setMemberId(memberId);
        }

        model.addAttribute("renewalDTO", renewalDTO);
        model.addAttribute("members", memberService.getAllMembers(org.springframework.data.domain.Pageable.unpaged()));
        model.addAttribute("plans", planService.getActivePlans());
        model.addAttribute("pageTitle", "Renew Membership");
        
        return "renew-form";
    }

    @PostMapping
    public String renewMembership(
            @Valid @ModelAttribute("renewalDTO") RenewalDTO renewalDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("members", memberService.getAllMembers(org.springframework.data.domain.Pageable.unpaged()));
            model.addAttribute("plans", planService.getActivePlans());
            return "renew-form";
        }

        try {
            membershipService.renewMembership(renewalDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Membership renewed successfully!");
            return "redirect:/members/" + renewalDTO.getMemberId();
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("members", memberService.getAllMembers(org.springframework.data.domain.Pageable.unpaged()));
            model.addAttribute("plans", planService.getActivePlans());
            return "renew-form";
        }
    }

    @GetMapping("/api/plan/{id}")
    public ResponseEntity<?> getPlanDetails(@PathVariable Long id) {
        try {
            MembershipPlan plan = planService.getPlanById(id);
            
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusDays(plan.getDurationDays());

            return ResponseEntity.ok(new Object() {
                public final Long planId = plan.getPlanId();
                public final String planName = plan.getPlanName();
                public final Integer durationDays = plan.getDurationDays();
                public final java.math.BigDecimal price = plan.getPrice();
                public final LocalDate startDate_result = startDate;
                public final LocalDate endDate_result = endDate;
            });
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new Object() {
                public final String error = e.getMessage();
            });
        }
    }

}

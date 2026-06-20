package com.gym.management.controller;

import com.gym.management.model.MembershipPlan;
import com.gym.management.service.MembershipPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/plans")
@RequiredArgsConstructor
public class MembershipPlanController {

    private final MembershipPlanService planService;

    @GetMapping
    public String listPlans(Model model) {
        model.addAttribute("plans", planService.getAllPlans());
        model.addAttribute("pageTitle", "Membership Plans");
        return "plans-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("plan", new MembershipPlan());
        model.addAttribute("pageTitle", "Add Plan");
        model.addAttribute("isEdit", false);
        return "plan-form";
    }

    @PostMapping("/add")
    public String addPlan(
            @Valid @ModelAttribute("plan") MembershipPlan plan,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "plan-form";
        }

        try {
            planService.createPlan(plan);
            redirectAttributes.addFlashAttribute("successMessage", "Plan added successfully!");
            return "redirect:/plans";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("isEdit", false);
            return "plan-form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        MembershipPlan plan = planService.getPlanById(id);
        model.addAttribute("plan", plan);
        model.addAttribute("pageTitle", "Edit Plan");
        model.addAttribute("isEdit", true);
        return "plan-form";
    }

    @PostMapping("/edit/{id}")
    public String editPlan(
            @PathVariable Long id,
            @Valid @ModelAttribute("plan") MembershipPlan planDetails,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "plan-form";
        }

        try {
            planService.updatePlan(id, planDetails);
            redirectAttributes.addFlashAttribute("successMessage", "Plan updated successfully!");
            return "redirect:/plans";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("isEdit", true);
            return "plan-form";
        }
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivatePlan(@PathVariable Long id) {
        try {
            planService.deactivatePlan(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Plan deactivated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePlan(@PathVariable Long id) {
        try {
            planService.deletePlan(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Plan deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

}

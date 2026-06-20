package com.gym.management.controller;

import com.gym.management.dto.DashboardDTO;
import com.gym.management.service.MemberService;
import com.gym.management.service.MembershipService;
import com.gym.management.service.ReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class DashboardController {

    private final MemberService memberService;
    private final MembershipService membershipService;
    private final ReminderService reminderService;

    @GetMapping
    public String dashboard(Model model) {
        long activeMembers = memberService.getActiveCount();
        long totalMembers = memberService.getAllMembers(org.springframework.data.domain.Pageable.unpaged()).getTotalElements();
        
        DashboardDTO dashboard = DashboardDTO.builder()
                .totalActiveMembers(activeMembers)
                .totalMembers(totalMembers)
                .monthlyRevenue(membershipService.getMonthlyRevenue())
                .pendingReminders(reminderService.getPendingReminderCount())
                .expiringMemberships(membershipService.getExpiringMemberships(7))
                .recentRegistrations(memberService.getRecentRegistrations())
                .build();

        model.addAttribute("dashboard", dashboard);
        model.addAttribute("pageTitle", "Dashboard");
        return "dashboard";
    }

}

package com.gym.management.controller;

import com.gym.management.service.MemberService;
import com.gym.management.service.MembershipService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final MembershipService membershipService;
    private final MemberService memberService;

    @GetMapping
    public String showReports(Model model) {
        // Monthly revenue breakdown
        List<Object[]> monthlyData = membershipService.getMonthlyRevenueData(LocalDate.now().getYear());
        Map<String, BigDecimal> monthlyRevenue = new TreeMap<>();
        
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        for (Object[] data : monthlyData) {
            int month = ((Number) data[0]).intValue();
            BigDecimal revenue = (BigDecimal) data[1];
            if (month > 0 && month <= 12) {
                monthlyRevenue.put(months[month - 1], revenue);
            }
        }

        // Registrations this month
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate endOfMonth = LocalDate.now();
        long registrationsThisMonth = memberService.countMembersRegisteredBetween(startOfMonth, endOfMonth);

        // Expiring memberships
        List<Object> expiringThisWeek = new ArrayList<>(membershipService.getExpiringMemberships(7).size());
        List<Object> expiringNextWeek = new ArrayList<>(membershipService.getExpiringMemberships(14).size() - 
                membershipService.getExpiringMemberships(7).size());

        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("registrationsThisMonth", registrationsThisMonth);
        model.addAttribute("expiringThisWeek", membershipService.getExpiringMemberships(7).size());
        model.addAttribute("expiringNextWeek", expiringNextWeek.size());
        model.addAttribute("totalActive", memberService.getActiveCount());
        model.addAttribute("pageTitle", "Reports");
        
        return "reports";
    }

}

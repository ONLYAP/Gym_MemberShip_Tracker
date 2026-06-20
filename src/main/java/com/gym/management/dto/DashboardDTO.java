package com.gym.management.dto;

import com.gym.management.model.Member;
import com.gym.management.model.Membership;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {

    private long totalActiveMembers;

    private long totalMembers;

    private BigDecimal monthlyRevenue;

    private long pendingReminders;

    private List<Membership> expiringMemberships;

    private List<Member> recentRegistrations;

}

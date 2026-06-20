package com.gym.management.scheduler;

import com.gym.management.service.MembershipService;
import com.gym.management.service.ReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MembershipExpiryScheduler {

    private final MembershipService membershipService;
    private final ReminderService reminderService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void markExpiredAndCreateReminders() {
        log.info("Running scheduled task: Mark expired memberships and create reminders");
        membershipService.markExpiredMemberships();
        reminderService.createReminders();
    }

    @Scheduled(fixedDelay = Long.MAX_VALUE)
    public void runOnStartup() {
        log.info("Running startup task: Mark expired memberships and create reminders for demo");
        membershipService.markExpiredMemberships();
        reminderService.createReminders();
    }

}

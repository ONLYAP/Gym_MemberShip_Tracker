package com.gym.management.service;

import com.gym.management.model.Reminder;
import com.gym.management.repository.ReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final MembershipService membershipService;

    public void createReminders() {
        // 7-day reminder
        createRemindersForType(7, Reminder.ReminderType.SEVEN_DAY);

        // 3-day reminder
        createRemindersForType(3, Reminder.ReminderType.THREE_DAY);

        // 1-day reminder
        createRemindersForType(1, Reminder.ReminderType.ONE_DAY);

        // Expired reminder
        createExpiredReminders();
    }

    private void createRemindersForType(int daysFromNow, Reminder.ReminderType type) {
        LocalDate reminderDate = LocalDate.now().plusDays(daysFromNow);
        var memberships = membershipService.getExpiringMemberships(daysFromNow);

        for (var membership : memberships) {
            if (membership.getEndDate().equals(reminderDate)) {
                boolean exists = reminderRepository
                        .existsByMembershipMembershipIdAndReminderType(membership.getMembershipId(), type);
                if (!exists) {
                    Reminder reminder = Reminder.builder()
                            .membership(membership)
                            .reminderDate(reminderDate)
                            .reminderType(type)
                            .isSent(false)
                            .build();
                    reminderRepository.save(reminder);
                }
            }
        }
    }

    private void createExpiredReminders() {
        var expiredMemberships = membershipService.getExpiringMemberships(0);

        for (var membership : expiredMemberships) {
            if (!membership.getEndDate().isAfter(LocalDate.now())) {
                boolean exists = reminderRepository
                        .existsByMembershipMembershipIdAndReminderType(membership.getMembershipId(), Reminder.ReminderType.EXPIRED);
                if (!exists) {
                    Reminder reminder = Reminder.builder()
                            .membership(membership)
                            .reminderDate(LocalDate.now())
                            .reminderType(Reminder.ReminderType.EXPIRED)
                            .isSent(false)
                            .build();
                    reminderRepository.save(reminder);
                }
            }
        }
    }

    public List<Reminder> getPendingReminders() {
        return reminderRepository.findPendingRemindersWithDetails();
    }

    public long getPendingReminderCount() {
        return reminderRepository.countByIsSentFalse();
    }

    public void markAsSent(Long reminderId) {
        Reminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new RuntimeException("Reminder not found"));
        reminder.setIsSent(true);
        reminder.setSentAt(LocalDateTime.now());
        reminderRepository.save(reminder);
    }

}

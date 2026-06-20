package com.gym.management.repository;

import com.gym.management.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByIsSentFalseOrderByReminderDateAsc();

    long countByIsSentFalse();

    boolean existsByMembershipMembershipIdAndReminderType(Long membershipId, Reminder.ReminderType reminderType);

    List<Reminder> findByMembershipMembershipId(Long membershipId);

    @Query("SELECT r FROM Reminder r JOIN FETCH r.membership m JOIN FETCH m.member JOIN FETCH m.plan WHERE r.isSent = false ORDER BY r.reminderDate ASC")
    List<Reminder> findPendingRemindersWithDetails();

}

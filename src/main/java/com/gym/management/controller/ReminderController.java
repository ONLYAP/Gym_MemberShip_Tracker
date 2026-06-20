package com.gym.management.controller;

import com.gym.management.model.Reminder;
import com.gym.management.service.ReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @GetMapping
    public String listReminders(Model model) {
        List<Reminder> reminders = reminderService.getPendingReminders();
        model.addAttribute("reminders", reminders);
        model.addAttribute("pageTitle", "Reminders");
        return "reminders";
    }

    @PostMapping("/api/send/{id}")
    public ResponseEntity<?> sendReminder(@PathVariable Long id) {
        try {
            reminderService.markAsSent(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Reminder sent successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/api/count")
    public ResponseEntity<?> getReminderCount() {
        long count = reminderService.getPendingReminderCount();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

}

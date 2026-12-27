package com.taimoor.library.controller;

import com.taimoor.library.dto.AdminStatsResponse;
import com.taimoor.library.service.AdminService;
import com.taimoor.library.service.ReminderService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private final AdminService admin;
    private final ReminderService reminders;

    public AdminController(AdminService admin, ReminderService reminders) {
        this.admin = admin;
        this.reminders = reminders;
    }

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return admin.stats();
    }

    @GetMapping("/reminders")
    public Map<String, List<String>> reminders() {
        return Map.of("reminders", reminders.buildReminders());
    }
}

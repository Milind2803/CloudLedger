package com.cloudledger.controller;

import com.cloudledger.dto.Dto.AdminUser;
import com.cloudledger.entity.User;
import com.cloudledger.exception.ApiException;
import com.cloudledger.repository.ReportRepository;
import com.cloudledger.repository.TransactionRepository;
import com.cloudledger.repository.UserRepository;
import com.cloudledger.security.CurrentUser;
import com.cloudledger.service.SchedulerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository users;
    private final TransactionRepository txns;
    private final ReportRepository reports;
    private final SchedulerService scheduler;
    private final CurrentUser current;

    public AdminController(UserRepository users, TransactionRepository txns, ReportRepository reports,
                           SchedulerService scheduler, CurrentUser current) {
        this.users = users;
        this.txns = txns;
        this.reports = reports;
        this.scheduler = scheduler;
        this.current = current;
    }

    @GetMapping("/users")
    public List<AdminUser> users() {
        return users.findAll().stream()
                .map(u -> new AdminUser(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isEnabled()))
                .toList();
    }

    @PutMapping("/users/{id}/status")
    public AdminUser status(@PathVariable Long id, @RequestParam boolean enabled) {
        User u = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        if (u.getId().equals(current.get().getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot disable your own account.");
        }
        u.setEnabled(enabled);
        users.save(u);
        return new AdminUser(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isEnabled());
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of("users", users.count(), "transactions", txns.count(), "reportsGenerated", reports.count());
    }

    /** Runs the recurring-expense job now (it normally runs every night). Useful for demos. */
    @PostMapping("/jobs/recurring")
    public Map<String, Object> runRecurring() {
        return Map.of("created", scheduler.runRecurring());
    }
}

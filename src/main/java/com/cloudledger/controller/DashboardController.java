package com.cloudledger.controller;

import com.cloudledger.dto.Dto.Summary;
import com.cloudledger.security.CurrentUser;
import com.cloudledger.service.DashboardService;
import com.cloudledger.util.DateUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;
    private final CurrentUser current;

    public DashboardController(DashboardService service, CurrentUser current) {
        this.service = service;
        this.current = current;
    }

    @GetMapping("/summary")
    public Summary summary(@RequestParam(required = false) String month) {
        return service.summary(current.get(), DateUtil.month(month));
    }

    @GetMapping("/categories")
    public List<Map<String, Object>> byCategory(@RequestParam(required = false) String month) {
        return service.byCategory(current.get(), DateUtil.month(month));
    }

    @GetMapping("/trend")
    public List<Map<String, Object>> trend(@RequestParam(required = false) String month) {
        return service.trend(current.get(), DateUtil.month(month), 6);
    }
}

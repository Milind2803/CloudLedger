package com.cloudledger.controller;

import com.cloudledger.dto.Dto.BudgetRequest;
import com.cloudledger.dto.Dto.BudgetStatus;
import com.cloudledger.entity.Budget;
import com.cloudledger.security.CurrentUser;
import com.cloudledger.service.BudgetService;
import com.cloudledger.util.DateUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetService service;
    private final CurrentUser current;

    public BudgetController(BudgetService service, CurrentUser current) {
        this.service = service;
        this.current = current;
    }

    @PostMapping
    public Budget create(@Valid @RequestBody BudgetRequest r) {
        return service.create(current.get(), r);
    }

    @GetMapping("/status")
    public List<BudgetStatus> status(@RequestParam(required = false) String month) {
        return service.status(current.get(), DateUtil.month(month));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        service.delete(current.get(), id);
        return Map.of("status", "deleted");
    }
}

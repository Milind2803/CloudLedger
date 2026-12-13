package com.cloudledger.controller;

import com.cloudledger.dto.Dto.RecurringRequest;
import com.cloudledger.entity.RecurringExpense;
import com.cloudledger.security.CurrentUser;
import com.cloudledger.service.RecurringService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recurring")
public class RecurringController {
    private final RecurringService service;
    private final CurrentUser current;

    public RecurringController(RecurringService service, CurrentUser current) {
        this.service = service;
        this.current = current;
    }

    @GetMapping
    public List<RecurringExpense> list() {
        return service.list(current.get());
    }

    @PostMapping
    public RecurringExpense create(@Valid @RequestBody RecurringRequest r) {
        return service.create(current.get(), r);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        service.delete(current.get(), id);
        return Map.of("status", "deleted");
    }
}

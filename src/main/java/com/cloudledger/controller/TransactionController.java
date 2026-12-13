package com.cloudledger.controller;

import com.cloudledger.dto.Dto.CategoryRequest;
import com.cloudledger.dto.Dto.TransactionRequest;
import com.cloudledger.entity.Category;
import com.cloudledger.entity.Transaction;
import com.cloudledger.security.CurrentUser;
import com.cloudledger.service.TransactionService;
import com.cloudledger.util.DateUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TransactionController {
    private final TransactionService service;
    private final CurrentUser current;

    public TransactionController(TransactionService service, CurrentUser current) {
        this.service = service;
        this.current = current;
    }

    @GetMapping("/transactions")
    public List<Transaction> list(@RequestParam(required = false) String month,
                                  @RequestParam(required = false) String type,
                                  @RequestParam(required = false) Long category) {
        return service.list(current.get(), DateUtil.month(month), type, category);
    }

    @PostMapping("/transactions")
    public Transaction create(@Valid @RequestBody TransactionRequest r) {
        return service.create(current.get(), r);
    }

    @PutMapping("/transactions/{id}")
    public Transaction update(@PathVariable Long id, @Valid @RequestBody TransactionRequest r) {
        return service.update(current.get(), id, r);
    }

    @DeleteMapping("/transactions/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        service.delete(current.get(), id);
        return Map.of("status", "deleted");
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return service.categories(current.get());
    }

    @PostMapping("/categories")
    public Category createCategory(@Valid @RequestBody CategoryRequest r) {
        return service.createCategory(current.get(), r);
    }
}

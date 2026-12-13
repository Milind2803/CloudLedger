package com.cloudledger.service;

import com.cloudledger.dto.Dto.RecurringRequest;
import com.cloudledger.entity.Category;
import com.cloudledger.entity.RecurringExpense;
import com.cloudledger.entity.User;
import com.cloudledger.exception.ApiException;
import com.cloudledger.repository.CategoryRepository;
import com.cloudledger.repository.RecurringRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecurringService {
    private final RecurringRepository recurring;
    private final CategoryRepository categories;

    public RecurringService(RecurringRepository recurring, CategoryRepository categories) {
        this.recurring = recurring;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<RecurringExpense> list(User u) {
        return recurring.findByUserIdOrderByNextDueDate(u.getId());
    }

    @Transactional
    public RecurringExpense create(User u, RecurringRequest r) {
        Category c = categories.findById(r.categoryId())
                .filter(x -> x.getUser() == null || x.getUser().getId().equals(u.getId()))
                .filter(x -> "EXPENSE".equals(x.getType()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid expense category."));
        RecurringExpense e = new RecurringExpense();
        e.setUser(u);
        e.setCategory(c);
        e.setDescription(r.description().trim());
        e.setAmount(r.amount());
        e.setFrequency(r.frequency());
        e.setNextDueDate(r.nextDueDate());
        return recurring.save(e);
    }

    @Transactional
    public void delete(User u, Long id) {
        recurring.delete(recurring.findByIdAndUserId(id, u.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Recurring expense not found.")));
    }
}

package com.cloudledger.service;

import com.cloudledger.dto.Dto.CategoryRequest;
import com.cloudledger.dto.Dto.TransactionRequest;
import com.cloudledger.entity.Category;
import com.cloudledger.entity.Transaction;
import com.cloudledger.entity.User;
import com.cloudledger.exception.ApiException;
import com.cloudledger.repository.CategoryRepository;
import com.cloudledger.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository txns;
    private final CategoryRepository categories;
    private final BudgetService budgets;

    public TransactionService(TransactionRepository txns, CategoryRepository categories, BudgetService budgets) {
        this.txns = txns;
        this.categories = categories;
        this.budgets = budgets;
    }

    @Transactional(readOnly = true)
    public List<Transaction> list(User u, YearMonth m, String type, Long categoryId) {
        return txns.findByUserIdAndTxnDateBetweenOrderByTxnDateDescIdDesc(u.getId(), m.atDay(1), m.atEndOfMonth())
                .stream()
                .filter(t -> type == null || type.isBlank() || t.getType().equals(type))
                .filter(t -> categoryId == null || t.getCategory().getId().equals(categoryId))
                .toList();
    }

    @Transactional
    public Transaction create(User u, TransactionRequest r) {
        Transaction t = new Transaction();
        t.setUser(u);
        apply(t, u, r);
        t = txns.save(t);
        afterSave(u, t);
        return t;
    }

    @Transactional
    public Transaction update(User u, Long id, TransactionRequest r) {
        Transaction t = find(u, id);
        apply(t, u, r);
        t = txns.save(t);
        afterSave(u, t);
        return t;
    }

    @Transactional
    public void delete(User u, Long id) {
        txns.delete(find(u, id));
    }

    @Transactional(readOnly = true)
    public List<Category> categories(User u) {
        return categories.findVisible(u.getId());
    }

    @Transactional
    public Category createCategory(User u, CategoryRequest r) {
        Category c = new Category(r.name().trim(), r.type());
        c.setUser(u);
        return categories.save(c);
    }

    private Transaction find(User u, Long id) {
        return txns.findByIdAndUserId(id, u.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction not found."));
    }

    private void afterSave(User u, Transaction t) {
        if ("EXPENSE".equals(t.getType())) {
            budgets.checkAlerts(u, t.getCategory().getId(), t.getTxnDate());
        }
    }

    private void apply(Transaction t, User u, TransactionRequest r) {
        Category c = categories.findById(r.categoryId())
                .filter(x -> x.getUser() == null || x.getUser().getId().equals(u.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid category."));
        if (!c.getType().equals(r.type())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Category type does not match the transaction type.");
        }
        t.setCategory(c);
        t.setAmount(r.amount());
        t.setType(r.type());
        t.setDescription(r.description());
        t.setTxnDate(r.txnDate());
    }
}

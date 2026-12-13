package com.cloudledger.service;

import com.cloudledger.dto.Dto.BudgetRequest;
import com.cloudledger.dto.Dto.BudgetStatus;
import com.cloudledger.entity.Budget;
import com.cloudledger.entity.Category;
import com.cloudledger.entity.User;
import com.cloudledger.exception.ApiException;
import com.cloudledger.repository.BudgetRepository;
import com.cloudledger.repository.CategoryRepository;
import com.cloudledger.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class BudgetService {
    private final BudgetRepository budgets;
    private final CategoryRepository categories;
    private final TransactionRepository txns;
    private final EmailService email;

    public BudgetService(BudgetRepository budgets, CategoryRepository categories,
                         TransactionRepository txns, EmailService email) {
        this.budgets = budgets;
        this.categories = categories;
        this.txns = txns;
        this.email = email;
    }

    @Transactional
    public Budget create(User u, BudgetRequest r) {
        Category c = categories.findById(r.categoryId())
                .filter(x -> x.getUser() == null || x.getUser().getId().equals(u.getId()))
                .filter(x -> "EXPENSE".equals(x.getType()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Choose a valid expense category."));
        YearMonth.parse(r.monthYear());
        if (budgets.findByUserIdAndCategoryIdAndMonthYear(u.getId(), c.getId(), r.monthYear()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "A budget already exists for this category and month.");
        }
        Budget b = new Budget();
        b.setUser(u);
        b.setCategory(c);
        b.setMonthYear(r.monthYear());
        b.setLimitAmount(r.limitAmount());
        b = budgets.save(b);
        checkAlerts(u, c.getId(), YearMonth.parse(r.monthYear()).atDay(1));
        return b;
    }

    @Transactional
    public void delete(User u, Long id) {
        Budget b = budgets.findByIdAndUserId(id, u.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Budget not found."));
        budgets.delete(b);
    }

    @Transactional(readOnly = true)
    public List<BudgetStatus> status(User u, YearMonth m) {
        return budgets.findByUserIdAndMonthYear(u.getId(), m.toString()).stream().map(b -> {
            BigDecimal spent = spent(u.getId(), b.getCategory().getId(), m);
            return new BudgetStatus(b.getId(), b.getCategory().getId(), b.getCategory().getName(),
                    b.getLimitAmount(), spent, percent(spent, b.getLimitAmount()));
        }).toList();
    }

    /** Sends an e-mail once at 80 % and once at 100 % of a budget. */
    @Transactional
    public void checkAlerts(User u, Long categoryId, LocalDate date) {
        YearMonth m = YearMonth.from(date);
        budgets.findByUserIdAndCategoryIdAndMonthYear(u.getId(), categoryId, m.toString()).ifPresent(b -> {
            int pct = percent(spent(u.getId(), categoryId, m), b.getLimitAmount());
            String cat = b.getCategory().getName();
            if (pct >= 100 && !b.isAlert100Sent()) {
                b.setAlert100Sent(true);
                b.setAlert80Sent(true);
                email.send(u.getEmail(), "CloudLedger: " + cat + " budget exceeded",
                        "Your " + cat + " spending for " + m + " is " + pct + "% of the monthly limit of "
                                + b.getLimitAmount() + ".");
            } else if (pct >= 80 && pct < 100 && !b.isAlert80Sent()) {
                b.setAlert80Sent(true);
                email.send(u.getEmail(), "CloudLedger: " + cat + " budget at " + pct + "%",
                        "You have used " + pct + "% of your " + cat + " budget for " + m + ".");
            }
            budgets.save(b);
        });
    }

    private BigDecimal spent(Long uid, Long cid, YearMonth m) {
        BigDecimal s = txns.sumExpense(uid, cid, m.atDay(1), m.atEndOfMonth());
        return s == null ? BigDecimal.ZERO : s;
    }

    public static int percent(BigDecimal spent, BigDecimal limit) {
        if (limit == null || limit.signum() == 0) {
            return 0;
        }
        return spent.multiply(BigDecimal.valueOf(100)).divide(limit, 0, RoundingMode.DOWN).intValue();
    }
}

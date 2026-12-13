package com.cloudledger.service;

import com.cloudledger.dto.Dto.Summary;
import com.cloudledger.entity.User;
import com.cloudledger.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final TransactionRepository txns;

    public DashboardService(TransactionRepository txns) {
        this.txns = txns;
    }

    public Summary summary(User u, YearMonth m) {
        BigDecimal income = nz(txns.sumByType(u.getId(), "INCOME", m.atDay(1), m.atEndOfMonth()));
        BigDecimal expense = nz(txns.sumByType(u.getId(), "EXPENSE", m.atDay(1), m.atEndOfMonth()));
        BigDecimal savings = income.subtract(expense);
        double rate = income.signum() == 0 ? 0
                : savings.multiply(BigDecimal.valueOf(100)).divide(income, 2, RoundingMode.HALF_UP).doubleValue();
        return new Summary(m.toString(), income, expense, savings, rate);
    }

    public List<Map<String, Object>> byCategory(User u, YearMonth m) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] row : txns.expenseByCategory(u.getId(), m.atDay(1), m.atEndOfMonth())) {
            Map<String, Object> e = new LinkedHashMap<>();
            e.put("category", row[0]);
            e.put("amount", row[1]);
            out.add(e);
        }
        return out;
    }

    /** Income and expense of the last N months, oldest first. */
    public List<Map<String, Object>> trend(User u, YearMonth end, int months) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (int i = months - 1; i >= 0; i--) {
            YearMonth m = end.minusMonths(i);
            Summary s = summary(u, m);
            Map<String, Object> e = new LinkedHashMap<>();
            e.put("month", m.toString());
            e.put("income", s.income());
            e.put("expense", s.expense());
            out.add(e);
        }
        return out;
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}

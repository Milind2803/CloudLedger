package com.cloudledger;

import com.cloudledger.service.BudgetService;
import com.cloudledger.util.DateUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DateUtilTest {

    @Test
    void nextDueDateFollowsFrequency() {
        LocalDate d = LocalDate.of(2026, 12, 1);
        assertEquals(LocalDate.of(2027, 1, 1), DateUtil.next(d, "MONTHLY"));
        assertEquals(LocalDate.of(2027, 3, 1), DateUtil.next(d, "QUARTERLY"));
        assertEquals(LocalDate.of(2027, 12, 1), DateUtil.next(d, "YEARLY"));
    }

    @Test
    void budgetPercentBoundaries() {
        BigDecimal limit = new BigDecimal("1000");
        assertEquals(79, BudgetService.percent(new BigDecimal("799.99"), limit));
        assertEquals(80, BudgetService.percent(new BigDecimal("800"), limit));
        assertEquals(100, BudgetService.percent(new BigDecimal("1000"), limit));
        assertEquals(107, BudgetService.percent(new BigDecimal("1070"), limit));
    }
}

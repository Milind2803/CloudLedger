package com.cloudledger.util;

import java.time.LocalDate;
import java.time.YearMonth;

public final class DateUtil {
    private DateUtil() {}

    /** Next due date of a recurring rule. */
    public static LocalDate next(LocalDate date, String frequency) {
        return switch (frequency) {
            case "QUARTERLY" -> date.plusMonths(3);
            case "YEARLY" -> date.plusYears(1);
            default -> date.plusMonths(1);
        };
    }

    /** Parses "yyyy-MM"; blank means the current month. */
    public static YearMonth month(String s) {
        return (s == null || s.isBlank()) ? YearMonth.now() : YearMonth.parse(s);
    }
}

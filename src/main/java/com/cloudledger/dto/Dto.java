package com.cloudledger.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Request and response objects of the REST API. */
public final class Dto {
    private Dto() {}

    public record RegisterRequest(
            @NotBlank(message = "Full name is required.") String fullName,
            @NotBlank(message = "E-mail is required.") @Email(message = "E-mail is not valid.") String email,
            @NotBlank(message = "Password is required.")
            @Size(min = 8, message = "Password must be at least 8 characters.") String password) {}

    public record LoginRequest(@NotBlank(message = "E-mail is required.") String email,
                               @NotBlank(message = "Password is required.") String password) {}

    public record AuthResponse(String token, String fullName, String email, String role) {}

    public record TransactionRequest(
            @NotNull(message = "Category is required.") Long categoryId,
            @NotNull(message = "Amount is required.")
            @DecimalMin(value = "0.01", message = "Amount must be greater than zero.") BigDecimal amount,
            @NotBlank(message = "Type is required.")
            @Pattern(regexp = "INCOME|EXPENSE", message = "Type must be INCOME or EXPENSE.") String type,
            String description,
            @NotNull(message = "Date is required.") LocalDate txnDate) {}

    public record CategoryRequest(
            @NotBlank(message = "Category name is required.") String name,
            @NotBlank @Pattern(regexp = "INCOME|EXPENSE", message = "Type must be INCOME or EXPENSE.") String type) {}

    public record BudgetRequest(
            @NotNull(message = "Category is required.") Long categoryId,
            @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}", message = "Month must be in the format yyyy-MM.") String monthYear,
            @NotNull(message = "Limit is required.")
            @DecimalMin(value = "0.01", message = "Limit must be greater than zero.") BigDecimal limitAmount) {}

    public record RecurringRequest(
            @NotNull(message = "Category is required.") Long categoryId,
            @NotBlank(message = "Description is required.") String description,
            @NotNull(message = "Amount is required.")
            @DecimalMin(value = "0.01", message = "Amount must be greater than zero.") BigDecimal amount,
            @NotBlank @Pattern(regexp = "MONTHLY|QUARTERLY|YEARLY", message = "Invalid frequency.") String frequency,
            @NotNull(message = "Next due date is required.") LocalDate nextDueDate) {}

    public record BudgetStatus(Long budgetId, Long categoryId, String category, BigDecimal limit,
                               BigDecimal spent, int percent) {}

    public record Summary(String month, BigDecimal income, BigDecimal expense, BigDecimal savings,
                          double savingsRate) {}

    public record AdminUser(Long id, String fullName, String email, String role, boolean enabled) {}
}

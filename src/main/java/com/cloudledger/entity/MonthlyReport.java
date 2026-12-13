package com.cloudledger.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "monthly_reports")
@Getter @Setter @NoArgsConstructor
public class MonthlyReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "month_year", nullable = false, length = 7)
    private String monthYear;

    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private double savingsRate;
    private boolean emailed;
    private LocalDateTime generatedAt = LocalDateTime.now();
}

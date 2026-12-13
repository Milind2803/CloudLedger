package com.cloudledger.repository;

import com.cloudledger.entity.RecurringExpense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecurringRepository extends JpaRepository<RecurringExpense, Long> {
    List<RecurringExpense> findByUserIdOrderByNextDueDate(Long uid);
    Optional<RecurringExpense> findByIdAndUserId(Long id, Long uid);
    List<RecurringExpense> findByActiveTrueAndNextDueDateLessThanEqual(LocalDate date);
}

package com.cloudledger.repository;

import com.cloudledger.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserIdAndMonthYear(Long uid, String monthYear);
    Optional<Budget> findByUserIdAndCategoryIdAndMonthYear(Long uid, Long cid, String monthYear);
    Optional<Budget> findByIdAndUserId(Long id, Long uid);
}

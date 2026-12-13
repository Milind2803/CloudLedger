package com.cloudledger.repository;

import com.cloudledger.entity.MonthlyReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<MonthlyReport, Long> {
}

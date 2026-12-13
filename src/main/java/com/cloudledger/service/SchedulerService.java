package com.cloudledger.service;

import com.cloudledger.entity.RecurringExpense;
import com.cloudledger.entity.Transaction;
import com.cloudledger.entity.User;
import com.cloudledger.repository.RecurringRepository;
import com.cloudledger.repository.TransactionRepository;
import com.cloudledger.repository.UserRepository;
import com.cloudledger.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

@Slf4j
@Service
public class SchedulerService {
    private final RecurringRepository recurring;
    private final TransactionRepository txns;
    private final UserRepository users;
    private final BudgetService budgets;
    private final ReportService reports;

    public SchedulerService(RecurringRepository recurring, TransactionRepository txns, UserRepository users,
                            BudgetService budgets, ReportService reports) {
        this.recurring = recurring;
        this.txns = txns;
        this.users = users;
        this.budgets = budgets;
        this.reports = reports;
    }

    /** Every day at 00:05 - creates the transactions of all recurring rules that are due. Returns the count. */
    @Scheduled(cron = "0 5 0 * * *")
    @Transactional
    public int runRecurring() {
        LocalDate today = LocalDate.now();
        int created = 0;
        for (RecurringExpense r : recurring.findByActiveTrueAndNextDueDateLessThanEqual(today)) {
            while (!r.getNextDueDate().isAfter(today)) {
                Transaction t = new Transaction();
                t.setUser(r.getUser());
                t.setCategory(r.getCategory());
                t.setAmount(r.getAmount());
                t.setType("EXPENSE");
                t.setDescription(r.getDescription() + " (recurring)");
                t.setTxnDate(r.getNextDueDate());
                txns.save(t);
                budgets.checkAlerts(r.getUser(), r.getCategory().getId(), t.getTxnDate());
                r.setNextDueDate(DateUtil.next(r.getNextDueDate(), r.getFrequency()));
                created++;
            }
            recurring.save(r);
        }
        log.info("Recurring job finished: {} transaction(s) created.", created);
        return created;
    }

    /** 1st of every month at 00:10 - builds and e-mails last month's report for every active user. */
    @Scheduled(cron = "0 10 0 1 * *")
    public void monthlyReports() {
        YearMonth last = YearMonth.now().minusMonths(1);
        for (User u : users.findByEnabledTrue()) {
            try {
                reports.generateAndEmail(u, last);
            } catch (Exception e) {
                log.error("Report failed for {}: {}", u.getEmail(), e.getMessage());
            }
        }
    }
}

package com.cloudledger.repository;

import com.cloudledger.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserIdAndTxnDateBetweenOrderByTxnDateDescIdDesc(Long uid, LocalDate d1, LocalDate d2);

    Optional<Transaction> findByIdAndUserId(Long id, Long uid);

    /** may return null when there are no rows */
    @Query("select sum(t.amount) from Transaction t where t.user.id = :uid and t.type = :type and t.txnDate between :d1 and :d2")
    BigDecimal sumByType(@Param("uid") Long uid, @Param("type") String type,
                         @Param("d1") LocalDate d1, @Param("d2") LocalDate d2);

    @Query("select t.category.name, sum(t.amount) from Transaction t where t.user.id = :uid and t.type = 'EXPENSE' "
            + "and t.txnDate between :d1 and :d2 group by t.category.name order by sum(t.amount) desc")
    List<Object[]> expenseByCategory(@Param("uid") Long uid, @Param("d1") LocalDate d1, @Param("d2") LocalDate d2);

    /** may return null when there are no rows */
    @Query("select sum(t.amount) from Transaction t where t.user.id = :uid and t.type = 'EXPENSE' "
            + "and t.category.id = :cid and t.txnDate between :d1 and :d2")
    BigDecimal sumExpense(@Param("uid") Long uid, @Param("cid") Long cid,
                          @Param("d1") LocalDate d1, @Param("d2") LocalDate d2);
}

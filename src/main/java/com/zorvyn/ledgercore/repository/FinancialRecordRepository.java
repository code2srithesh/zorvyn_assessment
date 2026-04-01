package com.zorvyn.ledgercore.repository;

import com.zorvyn.ledgercore.entity.FinancialRecord;
import com.zorvyn.ledgercore.entity.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository
        extends JpaRepository<FinancialRecord, Long>, JpaSpecificationExecutor<FinancialRecord> {

    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);

    Page<FinancialRecord> findByDeletedFalse(Pageable pageable);

    @Query("SELECT SUM(f.amount) FROM FinancialRecord f WHERE f.type = :type AND f.deleted = false")
    Optional<BigDecimal> sumAmountByTypeAndDeletedFalse(@Param("type") RecordType type);

    long countByDeletedFalse();

    @Query("SELECT f.category, SUM(f.amount) FROM FinancialRecord f WHERE f.deleted = false GROUP BY f.category")
    List<Object[]> getCategoryBreakdown();

    @Query("SELECT TO_CHAR(f.recordDate, 'YYYY-MM'), f.type, SUM(f.amount) " +
            "FROM FinancialRecord f WHERE f.deleted = false " +
            "GROUP BY TO_CHAR(f.recordDate, 'YYYY-MM'), f.type " +
            "ORDER BY TO_CHAR(f.recordDate, 'YYYY-MM') DESC")
    List<Object[]> getMonthlyTrends();
}
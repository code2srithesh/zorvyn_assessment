package com.zorvyn.ledgercore.repository;

import com.zorvyn.ledgercore.entity.FinancialRecord;
import com.zorvyn.ledgercore.entity.RecordType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecordSpecification {

    public static Specification<FinancialRecord> isNotDeleted() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isFalse(root.get("deleted"));
    }

    public static Specification<FinancialRecord> hasType(RecordType type) {
        return (root, query, criteriaBuilder) -> type == null ? null : criteriaBuilder.equal(root.get("type"), type);
    }

    public static Specification<FinancialRecord> hasCategory(String category) {
        return (root, query, criteriaBuilder) -> !StringUtils.hasText(category) ? null
                : criteriaBuilder.equal(root.get("category"), category);
    }

    public static Specification<FinancialRecord> amountBetween(BigDecimal min, BigDecimal max) {
        return (root, query, criteriaBuilder) -> {
            if (min != null && max != null) {
                return criteriaBuilder.between(root.get("amount"), min, max);
            } else if (min != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("amount"), min);
            } else if (max != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("amount"), max);
            }
            return null;
        };
    }

    public static Specification<FinancialRecord> dateBetween(LocalDate start, LocalDate end) {
        return (root, query, criteriaBuilder) -> {
            if (start != null && end != null) {
                return criteriaBuilder.between(root.get("recordDate"), start, end);
            } else if (start != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("recordDate"), start);
            } else if (end != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("recordDate"), end);
            }
            return null;
        };
    }

    public static Specification<FinancialRecord> notesContain(String keyword) {
        return (root, query, criteriaBuilder) -> !StringUtils.hasText(keyword) ? null
                : criteriaBuilder.like(criteriaBuilder.lower(root.get("notes")), "%" + keyword.toLowerCase() + "%");
    }
}
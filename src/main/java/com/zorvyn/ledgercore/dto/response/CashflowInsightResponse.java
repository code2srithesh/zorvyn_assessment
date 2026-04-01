package com.zorvyn.ledgercore.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashflowInsightResponse {
    private String highestExpenseCategory;
    private String highestIncomeCategory;
    private BigDecimal averageTransactionSize;
    private BigDecimal expenseToIncomeRatio;
}
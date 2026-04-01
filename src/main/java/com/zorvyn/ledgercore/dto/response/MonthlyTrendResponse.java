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
public class MonthlyTrendResponse {
    private String month; // e.g. "2023-10"
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
}
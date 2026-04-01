package com.zorvyn.ledgercore.service;

import com.zorvyn.ledgercore.dto.response.CashflowInsightResponse;
import com.zorvyn.ledgercore.dto.response.CategoryBreakdownResponse;
import com.zorvyn.ledgercore.dto.response.DashboardSummaryResponse;
import com.zorvyn.ledgercore.dto.response.MonthlyTrendResponse;
import com.zorvyn.ledgercore.entity.FinancialRecord;
import com.zorvyn.ledgercore.entity.RecordType;
import com.zorvyn.ledgercore.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public DashboardSummaryResponse getSummary() {
        BigDecimal totalIncome = recordRepository.sumAmountByTypeAndDeletedFalse(RecordType.INCOME)
                .orElse(BigDecimal.ZERO);
        BigDecimal totalExpense = recordRepository.sumAmountByTypeAndDeletedFalse(RecordType.EXPENSE)
                .orElse(BigDecimal.ZERO);
        long totalRecords = recordRepository.countByDeletedFalse();

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(totalIncome.subtract(totalExpense))
                .totalRecords(totalRecords)
                .build();
    }

    public List<CategoryBreakdownResponse> getCategoryBreakdown() {
        List<Object[]> rawData = recordRepository.getCategoryBreakdown();
        return rawData.stream()
                .map(obj -> new CategoryBreakdownResponse((String) obj[0], (BigDecimal) obj[1]))
                .collect(Collectors.toList());
    }

    public List<MonthlyTrendResponse> getMonthlyTrends() {
        List<Object[]> rawData = recordRepository.getMonthlyTrends();
        Map<String, MonthlyTrendResponse> trendMap = new LinkedHashMap<>(); // preserve order

        for (Object[] obj : rawData) {
            String month = (String) obj[0];
            RecordType type = (RecordType) obj[1];
            BigDecimal amount = (BigDecimal) obj[2];

            trendMap.putIfAbsent(month, MonthlyTrendResponse.builder()
                    .month(month)
                    .totalIncome(BigDecimal.ZERO)
                    .totalExpense(BigDecimal.ZERO)
                    .build());

            if (type == RecordType.INCOME) {
                trendMap.get(month).setTotalIncome(amount);
            } else {
                trendMap.get(month).setTotalExpense(amount);
            }
        }
        return new ArrayList<>(trendMap.values());
    }

    public CashflowInsightResponse getInsights() {
        // Compute in memory for demonstration or could be more complex specific
        // queries.
        // A clean assessment level implementation:
        List<FinancialRecord> records = recordRepository.findByDeletedFalse(PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        if (records.isEmpty())
            return new CashflowInsightResponse();

        Map<String, BigDecimal> expenseMap = new HashMap<>();
        Map<String, BigDecimal> incomeMap = new HashMap<>();
        BigDecimal sumAmount = BigDecimal.ZERO;

        for (FinancialRecord r : records) {
            sumAmount = sumAmount.add(r.getAmount());
            if (r.getType() == RecordType.EXPENSE) {
                expenseMap.merge(r.getCategory(), r.getAmount(), BigDecimal::add);
            } else {
                incomeMap.merge(r.getCategory(), r.getAmount(), BigDecimal::add);
            }
        }

        String maxExpCat = expenseMap.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey)
                .orElse("N/A");
        String maxIncCat = incomeMap.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey)
                .orElse("N/A");

        BigDecimal avgTxn = sumAmount.divide(BigDecimal.valueOf(records.size()), 2, RoundingMode.HALF_UP);

        BigDecimal totalInc = incomeMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalExp = expenseMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal ratio = totalInc.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : totalExp.divide(totalInc, 2, RoundingMode.HALF_UP);

        return CashflowInsightResponse.builder()
                .highestExpenseCategory(maxExpCat)
                .highestIncomeCategory(maxIncCat)
                .averageTransactionSize(avgTxn)
                .expenseToIncomeRatio(ratio)
                .build();
    }
}
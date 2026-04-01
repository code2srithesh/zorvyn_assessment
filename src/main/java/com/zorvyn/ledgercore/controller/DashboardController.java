package com.zorvyn.ledgercore.controller;

import com.zorvyn.ledgercore.dto.response.CashflowInsightResponse;
import com.zorvyn.ledgercore.dto.response.CategoryBreakdownResponse;
import com.zorvyn.ledgercore.dto.response.DashboardSummaryResponse;
import com.zorvyn.ledgercore.dto.response.MonthlyTrendResponse;
import com.zorvyn.ledgercore.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Analytics and Insights API")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Get high-level financial summary", description = "Accessible by all active users.")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<DashboardSummaryResponse> getSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }

    @GetMapping("/category-breakdown")
    @Operation(summary = "Get financial totals grouped by category")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<List<CategoryBreakdownResponse>> getCategoryBreakdown() {
        return ResponseEntity.ok(dashboardService.getCategoryBreakdown());
    }

    @GetMapping("/monthly-trends")
    @Operation(summary = "Get month-wise income/expense totals")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<List<MonthlyTrendResponse>> getMonthlyTrends() {
        return ResponseEntity.ok(dashboardService.getMonthlyTrends());
    }

    @GetMapping("/cashflow-insights")
    @Operation(summary = "Get smart cashflow insights")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<CashflowInsightResponse> getInsights() {
        return ResponseEntity.ok(dashboardService.getInsights());
    }
}
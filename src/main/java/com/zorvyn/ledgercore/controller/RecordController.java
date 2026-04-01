package com.zorvyn.ledgercore.controller;

import com.zorvyn.ledgercore.dto.request.RecordRequest;
import com.zorvyn.ledgercore.dto.response.RecordResponse;
import com.zorvyn.ledgercore.entity.RecordType;
import com.zorvyn.ledgercore.service.RecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/records")
@RequiredArgsConstructor
@Tag(name = "Financial Records", description = "Endpoints for managing financial ledgers")
@SecurityRequirement(name = "bearerAuth")
public class RecordController {

    private final RecordService recordService;

    @PostMapping
    @Operation(summary = "Create a new financial record", description = "Admin only allowed.")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RecordResponse> createRecord(@Valid @RequestBody RecordRequest request) {
        return new ResponseEntity<>(recordService.createRecord(request), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all financial records (with filters/pagination)", description = "Available to Analyst and Admin. Viewers can see records via dashboard endpoints if designed so.")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN', 'VIEWER')")
    public ResponseEntity<Page<RecordResponse>> getAllRecords(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) String keyword,
            Pageable pageable) {

        return ResponseEntity.ok(recordService.getAllRecords(type, category, startDate, endDate, minAmount, maxAmount,
                keyword, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get record by ID")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN', 'VIEWER')")
    public ResponseEntity<RecordResponse> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(recordService.getRecordById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing record", description = "Admin only allowed.")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RecordResponse> updateRecord(@PathVariable Long id,
            @Valid @RequestBody RecordRequest request) {
        return ResponseEntity.ok(recordService.updateRecord(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a record", description = "Admin only allowed.")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
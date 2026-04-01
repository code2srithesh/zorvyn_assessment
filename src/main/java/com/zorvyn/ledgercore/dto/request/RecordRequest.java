package com.zorvyn.ledgercore.dto.request;

import com.zorvyn.ledgercore.entity.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RecordRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be strictly positive")
    private BigDecimal amount;

    @NotNull(message = "Type is required")
    private RecordType type;

    @NotBlank(message = "Category is required")
    @Size(max = 100, message = "Category max length is 100")
    private String category;

    @NotNull(message = "RecordDate is required")
    private LocalDate recordDate;

    @Size(max = 500, message = "Notes max length is 500")
    private String notes;
}
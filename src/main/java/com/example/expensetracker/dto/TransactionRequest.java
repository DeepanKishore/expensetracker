package com.example.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.expensetracker.entity.TransactionType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransactionRequest {

    @NotNull
    private LocalDateTime dateTime;

    @NotBlank
    private String description;

    @NotBlank
    private String category;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private TransactionType type;
}

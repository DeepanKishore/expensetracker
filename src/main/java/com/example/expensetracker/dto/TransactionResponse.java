package com.example.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.example.expensetracker.entity.Transaction;
import com.example.expensetracker.entity.TransactionType;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransactionResponse {
    
    private Long id;
    private LocalDateTime dateTime;

    private BigDecimal amount;
    private String description;
    private String  category;
    private TransactionType type;


}

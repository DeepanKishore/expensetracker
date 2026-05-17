package com.example.expensetracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.expensetracker.dto.MonthlySummaryResponse;
import com.example.expensetracker.dto.TransactionRequest;
import com.example.expensetracker.dto.TransactionResponse;
import com.example.expensetracker.entity.Transaction;
import com.example.expensetracker.entity.TransactionType;
import com.example.expensetracker.repository.TRansactionREpository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TRansactionREpository transactionRepository;

    private TransactionResponse toResponse(Transaction request) {
        return TransactionResponse.builder().amount(request.getAmount())
        .id(request.getId())
                .category(request.getCategory())
                .dateTime(request.getDateTime())
                .description(request.getDescription())
                .type(request.getType())
                .build();
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Transaction tx = Transaction.builder()
                .amount(request.getAmount())
                .category(request.getCategory())
                .dateTime(request.getDateTime())
                .description(request.getDescription())
                .type(request.getType())
                .build();

        transactionRepository.save(tx);

        return toResponse(tx);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getById(Long id){
        return toResponse(transactionRepository.findById(id).orElseThrow(()-> new RuntimeException("Transaction not found")));
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {

        Transaction existing = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        existing.setAmount(request.getAmount());
        existing.setCategory(request.getCategory());
        existing.setDateTime(request.getDateTime());
        existing.setDescription(request.getDescription());
        existing.setType(request.getType());

        Transaction transaction = transactionRepository.save(existing);

        return toResponse(transaction);
    }

    @Transactional
    public void delete(Long id) {
        Transaction existing = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        transactionRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(
            TransactionType type,
            LocalDate from,
            LocalDate to,
            int page,
            int size,
            String sortBy,
            String direction

    ) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        LocalDateTime fromdate = from != null ? from.atStartOfDay() : null;
        LocalDateTime todate = to != null ? to.atTime(LocalTime.MAX) : null;

        Page<Transaction> txPage = transactionRepository.findByFilter(type, fromdate, todate, pageable);

        return txPage.map(this::toResponse);

    }

    @Transactional(readOnly = true)
    public MonthlySummaryResponse getMonthlySummaryResponse(int year, int month) {

        Object[] result = transactionRepository.getMonthlySummary(year, month);

        BigDecimal monthlyncome = (BigDecimal) result[0];
        BigDecimal totalExpense = (BigDecimal) result[1];
        BigDecimal net = monthlyncome.subtract(totalExpense);

        return MonthlySummaryResponse.builder()
                .year(year)
                .month(month)
                .totalIncome(monthlyncome)
                .totalExpense(totalExpense)
                .net(net)
                .build();
    }

}

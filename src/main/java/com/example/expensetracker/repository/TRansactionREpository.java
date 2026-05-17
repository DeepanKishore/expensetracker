package com.example.expensetracker.repository;

import java.time.LocalDateTime;

import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.expensetracker.entity.Transaction;
import com.example.expensetracker.entity.TransactionType;


public interface TRansactionREpository extends JpaRepository<Transaction, Long> {

     // Filter by optional type and date range, with pagination
    @Query("""
           SELECT t FROM Transaction t
           WHERE (:type IS NULL OR t.type = :type)
             AND (:from IS NULL OR t.dateTime >= :from)
             AND (:to IS NULL OR t.dateTime <= :to)
           """)
    Page<Transaction> findByFilter(TransactionType type,
        LocalDateTime from, LocalDateTime to, org.springframework.data.domain.Pageable pageable
    );


     // Monthly summary: total income, total expense for a given month/year
    @Query("""
           SELECT 
             COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END), 0),
             COALESCE(SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END), 0)
           FROM Transaction t
           WHERE YEAR(t.dateTime) = :year
             AND MONTH(t.dateTime) = :month
           """)
    Object[] getMonthlySummary(int year, int month);



    
}

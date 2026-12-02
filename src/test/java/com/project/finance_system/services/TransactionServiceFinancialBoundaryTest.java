package com.project.finance_system.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.project.finance_system.dto.MonthlySummaryResponse;
import com.project.finance_system.model.Transaction;
import com.project.finance_system.model.TransactionType;
import com.project.finance_system.repositories.TransactionRepository;

class TransactionServiceFinancialBoundaryTest {

    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final TransactionService transactionService = new TransactionService(transactionRepository);

    @Test
    void summarizeDecemberAggregatesMultipleTransactionsWithExactTwoDecimalPrecision() {
        YearMonth month = YearMonth.of(2026, 12);
        Transaction firstIncome = new Transaction(
            TransactionType.INCOME,
            new BigDecimal("100.10"),
            LocalDate.of(2026, 12, 1),
            "Part one"
        );
        Transaction secondIncome = new Transaction(
            TransactionType.INCOME,
            new BigDecimal("899.90"),
            LocalDate.of(2026, 12, 31),
            "Part two"
        );
        Transaction firstExpense = new Transaction(
            TransactionType.EXPENSE,
            new BigDecimal("250.25"),
            LocalDate.of(2026, 12, 10),
            "Rent"
        );
        Transaction secondExpense = new Transaction(
            TransactionType.EXPENSE,
            new BigDecimal("49.75"),
            LocalDate.of(2026, 12, 20),
            "Utilities"
        );
        when(transactionRepository.findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2027, 1, 1)
        )).thenReturn(List.of(firstIncome, secondIncome, firstExpense, secondExpense));

        MonthlySummaryResponse summary = transactionService.summarizeMonth(month);

        assertEquals(new MonthlySummaryResponse(
            "2026-12",
            new BigDecimal("1000.00"),
            new BigDecimal("300.00"),
            new BigDecimal("700.00"),
            "BRL"
        ), summary);
        verify(transactionRepository).findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2027, 1, 1)
        );
    }
}

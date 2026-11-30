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

class TransactionServiceMonthlySummaryEdgeTest {

    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final TransactionService transactionService = new TransactionService(transactionRepository);

    @Test
    void summarizeDecemberAggregatesMultipleTransactionsAndReturnsNegativeBalance() {
        YearMonth month = YearMonth.of(2026, 12);
        Transaction firstIncome = new Transaction(
            TransactionType.INCOME,
            new BigDecimal("1000.10"),
            LocalDate.of(2026, 12, 1),
            "Contract"
        );
        Transaction secondIncome = new Transaction(
            TransactionType.INCOME,
            new BigDecimal("399.90"),
            LocalDate.of(2026, 12, 15),
            "Bonus"
        );
        Transaction firstExpense = new Transaction(
            TransactionType.EXPENSE,
            new BigDecimal("750.25"),
            LocalDate.of(2026, 12, 10),
            "Rent"
        );
        Transaction secondExpense = new Transaction(
            TransactionType.EXPENSE,
            new BigDecimal("900.75"),
            LocalDate.of(2026, 12, 31),
            "Travel"
        );
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate endExclusive = LocalDate.of(2027, 1, 1);
        when(transactionRepository
            .findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(start, endExclusive))
            .thenReturn(List.of(firstIncome, firstExpense, secondIncome, secondExpense));

        MonthlySummaryResponse summary = transactionService.summarizeMonth(month);

        assertEquals(new MonthlySummaryResponse(
            "2026-12",
            new BigDecimal("1400.00"),
            new BigDecimal("1651.00"),
            new BigDecimal("-251.00"),
            "BRL"
        ), summary);
        verify(transactionRepository)
            .findByTransactionDateGreaterThanEqualAndTransactionDateLessThan(start, endExclusive);
    }
}

package com.project.finance_system.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.project.finance_system.dto.TransactionResponse;
import com.project.finance_system.services.TransactionService;

class TransactionControllerDateFilterTest {

    private final TransactionService transactionService = mock(TransactionService.class);
    private final TransactionController transactionController = new TransactionController(transactionService);

    @Test
    void findAllForwardsBothDateBoundariesToService() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 30);
        List<TransactionResponse> expected = List.of();
        when(transactionService.findAll(from, to)).thenReturn(expected);

        assertEquals(expected, transactionController.findAll(from, to));

        verify(transactionService).findAll(from, to);
    }

    @Test
    void findAllForwardsOnlyLowerDateBoundaryToService() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        when(transactionService.findAll(from, null)).thenReturn(List.of());

        assertEquals(List.of(), transactionController.findAll(from, null));

        verify(transactionService).findAll(from, null);
    }

    @Test
    void findAllForwardsOnlyUpperDateBoundaryToService() {
        LocalDate to = LocalDate.of(2026, 11, 30);
        when(transactionService.findAll(null, to)).thenReturn(List.of());

        assertEquals(List.of(), transactionController.findAll(null, to));

        verify(transactionService).findAll(null, to);
    }
}

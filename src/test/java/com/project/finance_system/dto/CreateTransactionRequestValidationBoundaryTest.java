package com.project.finance_system.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.project.finance_system.model.TransactionType;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class CreateTransactionRequestValidationBoundaryTest {

    private final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
    private final Validator validator = validatorFactory.getValidator();

    @AfterEach
    void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void acceptsMinimumPositiveAmountAndMaximumLengthDescription() {
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.INCOME,
            new BigDecimal("0.01"),
            LocalDate.of(2026, 12, 1),
            "x".repeat(255)
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsAmountsWithTooManyIntegerDigits() {
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.EXPENSE,
            new BigDecimal("100000000000000000.00"),
            LocalDate.of(2026, 12, 1),
            null
        );

        assertFalse(validator.validate(request).isEmpty());
        assertTrue(validator.validate(request).stream()
            .anyMatch(violation -> violation.getPropertyPath().toString().equals("amount")));
    }
}

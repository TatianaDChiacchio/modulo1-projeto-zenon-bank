package br.com.zenon.domain;

import br.com.zenon.domain.enums.TransactionType;

import java.math.BigDecimal;

public record Transaction(
        int step,
        TransactionType type,
        BigDecimal amount,
        Customer origin,
        Customer destination,
        boolean isFraud,
        boolean isFlaggedFraud
) {
    public Transaction {
        if (step < 1) {
            throw new IllegalArgumentException("step should be positive: " + step);
        }
        if (type == null) {
            throw new IllegalArgumentException("type should not be null");
        }
        if (amount == null) {
            throw new IllegalArgumentException("amount should not be null");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount should be positive: " + amount);
        }
        if (origin == null) {
            throw new IllegalArgumentException("origin should not be null");
        }
        if (destination == null) {
            throw new IllegalArgumentException("destination should not be null");
        }
    }

}

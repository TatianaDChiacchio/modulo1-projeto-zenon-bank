package br.com.zenon.domain;

import java.math.BigDecimal;

public record Customer(
        String name,
        BigDecimal oldBalance,
        BigDecimal newBalance
) {
    public Customer {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name should not be empty");
        }
        if (oldBalance == null) {
            throw new IllegalArgumentException("oldBalance should not be null");
        }
        if (oldBalance.signum() < 0) {
            throw new IllegalArgumentException("oldBalance should be positive: " + oldBalance);
        }
        if (newBalance == null) {
            throw new IllegalArgumentException("newBalance should not be null");
        }
        if (newBalance.signum() < 0) {
            throw new IllegalArgumentException("newBalance should be positive: " + newBalance);
        }
    }


}

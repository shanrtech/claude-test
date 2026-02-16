package com.bos.t24.entity;

import java.math.BigDecimal;

public record TransactionEntity(
        String transactionReference,
        String transactionType,
        String orderReference,
        BigDecimal nominal,
        BigDecimal blockedPosition,
        String status
) {
}

package com.bos.t24.dto;

import java.math.BigDecimal;

public record TransactionDto(
        String transactionReference,
        String transactionType,
        String orderReference,
        BigDecimal nominal,
        BigDecimal blockedPosition,
        String status
) {
}

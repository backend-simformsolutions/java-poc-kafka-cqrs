package com.poc.command.tools;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderPlacedEvent(
        UUID orderId,
        String customerId,
        BigDecimal totalAmount,
        String status,
        Instant createdAt,
        String createdBy
) {
}

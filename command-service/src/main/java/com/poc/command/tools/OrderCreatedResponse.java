package com.poc.command.tools;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedResponse(
        UUID orderId,
        String customerId,
        BigDecimal totalAmount,
        Instant createdAt
) {
}

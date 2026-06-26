package com.poc.query.tools;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderViewResponse(
        UUID orderId,
        String customerId,
        BigDecimal totalAmount,
        String status,
        Instant createdAt
) {
}

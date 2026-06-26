package com.poc.query.tools;

import java.time.Instant;
import java.util.UUID;

public record EventAuditResponse(
        UUID id,
        String eventType,
        String aggregateId,
        String payload,
        Instant consumedAt
) {
}

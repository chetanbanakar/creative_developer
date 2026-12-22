package com.chetanbanakar.portfolio.model;

import java.time.Instant;
import java.util.Map;

public record FieldTask(
        String id,
        String title,
        String site,
        long version,
        String status,
        Map<String, String> payload,
        Instant updatedAt
) {
}

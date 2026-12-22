package com.chetanbanakar.portfolio.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record SyncTaskRequest(
        @NotBlank(message = "id is required")
        String id,
        @NotBlank(message = "title is required")
        String title,
        @NotBlank(message = "site is required")
        String site,
        @Min(value = 0, message = "clientVersion must be non-negative")
        long clientVersion,
        @NotBlank(message = "status is required")
        String status,
        Map<String, String> payload
) {
}

package com.chetanbanakar.portfolio.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SyncBatchRequest(
        @NotBlank(message = "deviceId is required")
        String deviceId,
        @NotEmpty(message = "tasks must not be empty")
        List<@Valid SyncTaskRequest> tasks
) {
}

package com.chetanbanakar.portfolio.dto;

import com.chetanbanakar.portfolio.model.FieldTask;

public record SyncConflict(
        String taskId,
        long clientVersion,
        long serverVersion,
        String reason,
        FieldTask serverSnapshot
) {
}

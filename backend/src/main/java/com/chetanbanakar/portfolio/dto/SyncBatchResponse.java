package com.chetanbanakar.portfolio.dto;

import com.chetanbanakar.portfolio.model.FieldTask;
import java.time.Instant;
import java.util.List;

public record SyncBatchResponse(
        String deviceId,
        int received,
        int syncedCount,
        int conflictCount,
        List<FieldTask> syncedTasks,
        List<SyncConflict> conflicts,
        Instant processedAt
) {
}

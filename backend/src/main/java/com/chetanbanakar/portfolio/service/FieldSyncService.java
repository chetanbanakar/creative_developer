package com.chetanbanakar.portfolio.service;

import com.chetanbanakar.portfolio.dto.PageResponse;
import com.chetanbanakar.portfolio.dto.SyncBatchRequest;
import com.chetanbanakar.portfolio.dto.SyncBatchResponse;
import com.chetanbanakar.portfolio.dto.SyncConflict;
import com.chetanbanakar.portfolio.dto.SyncTaskRequest;
import com.chetanbanakar.portfolio.model.FieldTask;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Demonstrates offline-first synchronisation with optimistic version-based
 * conflict detection and multithreaded batch processing using ExecutorService.
 */
@Service
public class FieldSyncService {

    private final ExecutorService syncExecutor;
    private final int maxBatchSize;
    private final ConcurrentHashMap<String, FieldTask> taskStore = new ConcurrentHashMap<>();

    public FieldSyncService(
            @Qualifier("syncExecutorService") ExecutorService syncExecutor,
            @Value("${portfolio.sync.max-batch-size:100}") int maxBatchSize) {
        this.syncExecutor = syncExecutor;
        this.maxBatchSize = maxBatchSize;
        seedSampleTasks();
    }

    public SyncBatchResponse processBatch(SyncBatchRequest request) {
        if (request.tasks().size() > maxBatchSize) {
            throw new IllegalArgumentException(
                    "Batch size exceeds maximum allowed limit of " + maxBatchSize);
        }

        List<CompletableFuture<SyncItemOutcome>> futures = request.tasks().stream()
                .map(taskReq -> CompletableFuture.supplyAsync(() -> applyTaskUpdate(taskReq), syncExecutor))
                .toList();

        List<FieldTask> synced = new ArrayList<>();
        List<SyncConflict> conflicts = new ArrayList<>();

        for (CompletableFuture<SyncItemOutcome> future : futures) {
            SyncItemOutcome outcome = future.join();
            if (outcome.conflict() != null) {
                conflicts.add(outcome.conflict());
            } else {
                synced.add(outcome.task());
            }
        }

        return new SyncBatchResponse(
                request.deviceId(),
                request.tasks().size(),
                synced.size(),
                conflicts.size(),
                synced,
                conflicts,
                Instant.now()
        );
    }

    public PageResponse<FieldTask> listTasks(int page, int size, String site) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
        }

        List<FieldTask> filtered = taskStore.values().stream()
                .filter(task -> site == null || site.isBlank() || task.site().equalsIgnoreCase(site))
                .sorted(Comparator.comparing(FieldTask::id))
                .toList();

        int totalItems = filtered.size();
        int totalPages = totalItems == 0 ? 0 : (int) Math.ceil((double) totalItems / size);
        int fromIndex = Math.min(page * size, totalItems);
        int toIndex = Math.min(fromIndex + size, totalItems);

        return new PageResponse<>(
                filtered.subList(fromIndex, toIndex),
                page,
                size,
                totalItems,
                totalPages
        );
    }

    private SyncItemOutcome applyTaskUpdate(SyncTaskRequest request) {
        AtomicReference<SyncConflict> conflictRef = new AtomicReference<>();

        FieldTask result = taskStore.compute(request.id(), (id, existing) -> {
            Map<String, String> safePayload = request.payload() == null ? Map.of() : Map.copyOf(request.payload());
            if (existing == null) {
                return new FieldTask(
                        id,
                        request.title(),
                        request.site(),
                        1L,
                        request.status(),
                        safePayload,
                        Instant.now()
                );
            }
            if (request.clientVersion() < existing.version()) {
                conflictRef.set(new SyncConflict(
                        id,
                        request.clientVersion(),
                        existing.version(),
                        "Stale client version; fetch latest server snapshot and retry.",
                        existing
                ));
                return existing;
            }
            return new FieldTask(
                    id,
                    request.title(),
                    request.site(),
                    existing.version() + 1L,
                    request.status(),
                    safePayload,
                    Instant.now()
            );
        });

        if (conflictRef.get() != null) {
            return new SyncItemOutcome(null, conflictRef.get());
        }
        return new SyncItemOutcome(result, null);
    }

    private void seedSampleTasks() {
        taskStore.put("TASK-1001", new FieldTask(
                "TASK-1001",
                "Highway Signage Inspection",
                "MEL-NORTH",
                2L,
                "IN_PROGRESS",
                Map.of("priority", "HIGH", "formId", "EZY-INSPECT-04"),
                Instant.now()
        ));
        taskStore.put("TASK-1002", new FieldTask(
                "TASK-1002",
                "Campus HVAC Preventive Check",
                "BLR-CAMPUS",
                1L,
                "ASSIGNED",
                Map.of("priority", "MEDIUM", "formId", "EZY-MAINT-12"),
                Instant.now()
        ));
    }

    private record SyncItemOutcome(FieldTask task, SyncConflict conflict) {
    }
}

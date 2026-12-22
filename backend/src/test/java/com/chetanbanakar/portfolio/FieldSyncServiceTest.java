package com.chetanbanakar.portfolio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.chetanbanakar.portfolio.dto.PageResponse;
import com.chetanbanakar.portfolio.dto.SyncBatchRequest;
import com.chetanbanakar.portfolio.dto.SyncBatchResponse;
import com.chetanbanakar.portfolio.dto.SyncTaskRequest;
import com.chetanbanakar.portfolio.model.FieldTask;
import com.chetanbanakar.portfolio.service.FieldSyncService;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FieldSyncServiceTest {

    private ExecutorService executorService;
    private FieldSyncService syncService;

    @BeforeEach
    void setUp() {
        executorService = Executors.newFixedThreadPool(2);
        syncService = new FieldSyncService(executorService, 10);
    }

    @AfterEach
    void tearDown() {
        executorService.shutdownNow();
    }

    @Test
    void processBatchCreatesNewTaskAndDetectsStaleVersionConflict() {
        SyncBatchRequest request = new SyncBatchRequest(
                "android-device-01",
                List.of(
                        new SyncTaskRequest(
                                "TASK-2001",
                                "Bridge Joint Audit",
                                "SYD-WEST",
                                0,
                                "COMPLETED",
                                Map.of("gps", "-33.8688,151.2093")
                        ),
                        new SyncTaskRequest(
                                "TASK-1001",
                                "Highway Signage Inspection",
                                "MEL-NORTH",
                                1,
                                "COMPLETED",
                                Map.of("notes", "Outdated local copy")
                        )
                )
        );

        SyncBatchResponse response = syncService.processBatch(request);

        assertEquals(2, response.received());
        assertEquals(1, response.syncedCount());
        assertEquals(1, response.conflictCount());
        assertEquals("TASK-2001", response.syncedTasks().get(0).id());
        assertEquals(1L, response.syncedTasks().get(0).version());
        assertEquals("TASK-1001", response.conflicts().get(0).taskId());
        assertEquals(2L, response.conflicts().get(0).serverVersion());
    }

    @Test
    void listTasksSupportsSiteFilterAndPagination() {
        PageResponse<FieldTask> page = syncService.listTasks(0, 1, "BLR-CAMPUS");

        assertEquals(1, page.totalItems());
        assertEquals(1, page.totalPages());
        assertEquals("TASK-1002", page.items().get(0).id());
    }

    @Test
    void listTasksRejectsInvalidPageSize() {
        assertThrows(IllegalArgumentException.class, () -> syncService.listTasks(0, 0, null));
    }
}

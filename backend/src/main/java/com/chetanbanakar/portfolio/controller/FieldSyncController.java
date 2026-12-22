package com.chetanbanakar.portfolio.controller;

import com.chetanbanakar.portfolio.dto.PageResponse;
import com.chetanbanakar.portfolio.dto.SyncBatchRequest;
import com.chetanbanakar.portfolio.dto.SyncBatchResponse;
import com.chetanbanakar.portfolio.model.FieldTask;
import com.chetanbanakar.portfolio.service.FieldSyncService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sync")
public class FieldSyncController {

    private final FieldSyncService fieldSyncService;

    public FieldSyncController(FieldSyncService fieldSyncService) {
        this.fieldSyncService = fieldSyncService;
    }

    @PostMapping("/batch")
    public SyncBatchResponse syncBatch(@Valid @RequestBody SyncBatchRequest request) {
        return fieldSyncService.processBatch(request);
    }

    @GetMapping("/tasks")
    public PageResponse<FieldTask> listTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String site) {
        return fieldSyncService.listTasks(page, size, site);
    }
}

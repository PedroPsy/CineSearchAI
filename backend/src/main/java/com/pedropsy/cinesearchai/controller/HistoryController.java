package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.dto.SearchHistoryResponse;
import com.pedropsy.cinesearchai.service.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes the recent searches saved by the application.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/v1/history", "/history"})
@Tag(name = "History")
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping
    @Operation(summary = "List recent searches")
    public List<SearchHistoryResponse> list() {
        return historyService.listRecentSearches();
    }

    @DeleteMapping("/{historyId}")
    @Operation(summary = "Delete a history entry")
    public ResponseEntity<Void> delete(@PathVariable Long historyId) {
        historyService.deleteHistory(historyId);
        return ResponseEntity.noContent().build();
    }
}

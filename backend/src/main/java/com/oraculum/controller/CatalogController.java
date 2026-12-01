package com.oraculum.controller;

import com.oraculum.dto.CatalogDtos.*;
import com.oraculum.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Catalog & Telemetry", description = "Categories, candidate search, submissions, and global game statistics")
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping("/categories")
    @Operation(summary = "List all active categories with verified candidate counts")
    public ResponseEntity<List<CategoryDto>> getCategories() {
        return ResponseEntity.ok(catalogService.getActiveCategories());
    }

    @PostMapping("/categories")
    @Operation(summary = "Create a custom user-defined category")
    public ResponseEntity<CategoryDto> createCustomCategory(@Valid @RequestBody CreateCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createCustomCategory(request));
    }

    @GetMapping("/candidates/search")
    @Operation(summary = "Search verified candidates by name or description without loading the full database")
    public ResponseEntity<List<CandidateSummaryDto>> searchCandidates(
            @RequestParam(name = "q", defaultValue = "") String query,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "limit", defaultValue = "15") int limit) {
        return ResponseEntity.ok(catalogService.searchCandidates(query, categoryId, limit));
    }

    @PostMapping("/candidates")
    @Operation(summary = "Submit a new candidate to the moderated knowledge base queue")
    public ResponseEntity<Map<String, Object>> submitCandidate(@Valid @RequestBody CreateCandidateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.submitPublicCandidate(request));
    }

    @GetMapping("/candidates/attributes")
    @Operation(summary = "List active attributes and their corresponding questions for candidate creation")
    public ResponseEntity<List<AttributeDto>> listAttributes() {
        return ResponseEntity.ok(catalogService.listPublicAttributes());
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get real-time global game telemetry and accuracy statistics")
    public ResponseEntity<PublicStatsDto> getStatistics() {
        return ResponseEntity.ok(catalogService.getPublicStatistics());
    }
}

package com.oraculum.controller;

import com.oraculum.dto.AdminDtos.*;
import com.oraculum.dto.CatalogDtos.*;
import com.oraculum.model.ModerationStatus;
import com.oraculum.service.AdminService;
import com.oraculum.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@Tag(name = "Admin Dashboard", description = "Protected RBAC endpoints for candidate, attribute, moderation, and analytics management")
public class AdminController {

    private final AdminService adminService;
    private final CatalogService catalogService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get complete admin dashboard analytics, low-confidence guesses, and moderation counts")
    public ResponseEntity<AdminDashboardDto> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardOverview());
    }

    @GetMapping("/candidates")
    @Operation(summary = "List all candidates for admin management")
    public ResponseEntity<List<CandidateSummaryDto>> listCandidates() {
        return ResponseEntity.ok(adminService.listAllCandidates());
    }

    @GetMapping("/candidates/{id}")
    @Operation(summary = "Get full candidate details including all attribute values and confidences")
    public ResponseEntity<CandidateDetailDto> getCandidate(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getCandidateDetail(id));
    }

    @PostMapping("/candidates")
    @Operation(summary = "Create a verified candidate directly as Admin")
    public ResponseEntity<CandidateDetailDto> createCandidate(@Valid @RequestBody CreateCandidateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createVerifiedCandidate(request));
    }

    @PutMapping("/candidates/{id}")
    @Operation(summary = "Update an existing candidate and its attribute profile")
    public ResponseEntity<CandidateDetailDto> updateCandidate(
            @PathVariable Long id,
            @Valid @RequestBody CreateCandidateRequest request) {
        return ResponseEntity.ok(adminService.updateCandidate(id, request));
    }

    @DeleteMapping("/candidates/{id}")
    @Operation(summary = "Delete a candidate")
    public ResponseEntity<Map<String, String>> deleteCandidate(@PathVariable Long id) {
        adminService.deleteCandidate(id);
        return ResponseEntity.ok(Map.of("message", "Candidate deleted successfully"));
    }

    @PostMapping("/candidates/import-csv")
    @Operation(summary = "Bulk import candidates and attributes from CSV content")
    public ResponseEntity<CsvImportResponse> importCsv(@Valid @RequestBody CsvImportRequest request) {
        return ResponseEntity.ok(adminService.importCandidatesCsv(request.csvContent()));
    }

    @GetMapping("/attributes")
    @Operation(summary = "List all attributes and their mapped questions")
    public ResponseEntity<List<AttributeDto>> listAttributes() {
        return ResponseEntity.ok(adminService.listAllAttributes());
    }

    @PostMapping("/attributes")
    @Operation(summary = "Create a new attribute and its natural-language question")
    public ResponseEntity<AttributeDto> createAttribute(@Valid @RequestBody CreateAttributeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createAttributeWithQuestion(request));
    }

    @PutMapping("/attributes/{id}")
    @Operation(summary = "Update an attribute weight and question text")
    public ResponseEntity<AttributeDto> updateAttribute(
            @PathVariable Long id,
            @Valid @RequestBody CreateAttributeRequest request) {
        return ResponseEntity.ok(adminService.updateAttributeWithQuestion(id, request));
    }

    @DeleteMapping("/attributes/{id}")
    @Operation(summary = "Delete an attribute")
    public ResponseEntity<Map<String, String>> deleteAttribute(@PathVariable Long id) {
        adminService.deleteAttribute(id);
        return ResponseEntity.ok(Map.of("message", "Attribute deleted successfully"));
    }

    @PostMapping("/categories")
    @Operation(summary = "Create a new category")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createCustomCategory(request));
    }

    @DeleteMapping("/categories/{id}")
    @Operation(summary = "Deactivate a category")
    public ResponseEntity<Map<String, String>> deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
        return ResponseEntity.ok(Map.of("message", "Category deactivated"));
    }

    @GetMapping("/submissions")
    @Operation(summary = "List candidate submissions filtered by moderation status")
    public ResponseEntity<List<SubmissionDto>> listSubmissions(
            @RequestParam(name = "status", required = false) ModerationStatus status) {
        return ResponseEntity.ok(adminService.listSubmissions(status));
    }

    @PostMapping("/submissions/{id}/approve")
    @Operation(summary = "Approve a candidate submission and assimilate it into the verified knowledge base")
    public ResponseEntity<CandidateDetailDto> approveSubmission(
            @PathVariable Long id,
            @RequestBody(required = false) ReviewSubmissionRequest request) {
        return ResponseEntity.ok(adminService.approveSubmission(id, request));
    }

    @PostMapping("/submissions/{id}/reject")
    @Operation(summary = "Reject a candidate submission")
    public ResponseEntity<SubmissionDto> rejectSubmission(
            @PathVariable Long id,
            @RequestBody(required = false) ReviewSubmissionRequest request) {
        return ResponseEntity.ok(adminService.rejectSubmission(id, request));
    }
}

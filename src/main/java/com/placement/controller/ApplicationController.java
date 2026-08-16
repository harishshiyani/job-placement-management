package com.placement.controller;

import com.placement.dto.ApiResponse;
import com.placement.dto.ApplicationRequest;
import com.placement.dto.ApplicationStatusUpdateRequest;
import com.placement.model.Application;
import com.placement.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    private final ApplicationService applicationService;

    @Autowired
    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Application>>> getAllApplications(
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String status) {
        List<Application> applications = applicationService.searchAndFilter(jobId, studentId, status);
        return ResponseEntity.ok(ApiResponse.success("Applications retrieved successfully", applications));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Application>> getApplicationById(@PathVariable Long id) {
        Application application = applicationService.getApplicationById(id);
        return ResponseEntity.ok(ApiResponse.success("Application retrieved successfully", application));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Application>> apply(@Valid @RequestBody ApplicationRequest request) {
        Application created = applicationService.apply(request);
        return new ResponseEntity<>(ApiResponse.success("Application submitted successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Application>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        Application updated = applicationService.updateStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Application status updated to " + updated.getStatus(), updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteApplication(@PathVariable Long id) {
        applicationService.deleteApplication(id);
        return ResponseEntity.ok(ApiResponse.success("Application deleted successfully", null));
    }
}

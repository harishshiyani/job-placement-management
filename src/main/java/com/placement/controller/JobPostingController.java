package com.placement.controller;

import com.placement.dto.ApiResponse;
import com.placement.model.JobPosting;
import com.placement.service.JobPostingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobPostingController {

    private final JobPostingService jobPostingService;

    @Autowired
    public JobPostingController(JobPostingService jobPostingService) {
        this.jobPostingService = jobPostingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<JobPosting>>> getAllJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) Double minCgpa) {
        List<JobPosting> jobs = jobPostingService.searchAndFilterJobs(keyword, status, jobType, minCgpa);
        return ResponseEntity.ok(ApiResponse.success("Jobs retrieved successfully", jobs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobPosting>> getJobById(@PathVariable Long id) {
        JobPosting job = jobPostingService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success("Job retrieved successfully", job));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<JobPosting>> createJob(
            @RequestParam Long companyId,
            @Valid @RequestBody JobPosting jobPosting) {
        JobPosting created = jobPostingService.createJob(jobPosting, companyId);
        return new ResponseEntity<>(ApiResponse.success("Job Posting created successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<JobPosting>> updateJob(
            @PathVariable Long id,
            @RequestParam(required = false) Long companyId,
            @Valid @RequestBody JobPosting jobPosting) {
        JobPosting updated = jobPostingService.updateJob(id, jobPosting, companyId);
        return ResponseEntity.ok(ApiResponse.success("Job Posting updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long id) {
        jobPostingService.deleteJob(id);
        return ResponseEntity.ok(ApiResponse.success("Job Posting deleted successfully", null));
    }
}

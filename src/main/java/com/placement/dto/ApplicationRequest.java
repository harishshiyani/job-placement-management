package com.placement.dto;

import javax.validation.constraints.NotNull;

public class ApplicationRequest {

    @NotNull(message = "Job ID is required")
    private Long jobId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private String interviewerRemarks;

    public ApplicationRequest() {}

    public ApplicationRequest(Long jobId, Long studentId, String interviewerRemarks) {
        this.jobId = jobId;
        this.studentId = studentId;
        this.interviewerRemarks = interviewerRemarks;
    }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getInterviewerRemarks() { return interviewerRemarks; }
    public void setInterviewerRemarks(String interviewerRemarks) { this.interviewerRemarks = interviewerRemarks; }
}

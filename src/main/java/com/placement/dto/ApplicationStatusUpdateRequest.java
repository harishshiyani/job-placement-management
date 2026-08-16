package com.placement.dto;

import javax.validation.constraints.NotBlank;

public class ApplicationStatusUpdateRequest {

    @NotBlank(message = "Status is required")
    private String status; // APPLIED, SHORTLISTED, ONLINE_ASSESSMENT, TECHNICAL_INTERVIEW, HR_INTERVIEW, SELECTED, REJECTED

    private String currentRound;
    private String interviewerRemarks;
    private Double offerPackage;

    public ApplicationStatusUpdateRequest() {}

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCurrentRound() { return currentRound; }
    public void setCurrentRound(String currentRound) { this.currentRound = currentRound; }

    public String getInterviewerRemarks() { return interviewerRemarks; }
    public void setInterviewerRemarks(String interviewerRemarks) { this.interviewerRemarks = interviewerRemarks; }

    public Double getOfferPackage() { return offerPackage; }
    public void setOfferPackage(Double offerPackage) { this.offerPackage = offerPackage; }
}

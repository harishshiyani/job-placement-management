package com.placement.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications",
       uniqueConstraints = {@UniqueConstraint(columnNames = {"job_id", "student_id"})})
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_id", nullable = false)
    @JsonIgnoreProperties({"applications", "description", "responsibilities"})
    private JobPosting jobPosting;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnoreProperties("applications")
    private Student student;

    @Column(name = "apply_date", nullable = false)
    private LocalDate applyDate;

    @Column(length = 50, nullable = false)
    private String status = "APPLIED"; // APPLIED, SHORTLISTED, ONLINE_ASSESSMENT, TECHNICAL_INTERVIEW, HR_INTERVIEW, SELECTED, REJECTED

    @Column(name = "current_round", length = 100)
    private String currentRound = "Application Review";

    @Column(name = "interviewer_remarks", columnDefinition = "TEXT")
    private String interviewerRemarks;

    @Column(name = "offer_package")
    private Double offerPackage;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Application() {
    }

    public Application(JobPosting jobPosting, Student student, LocalDate applyDate, String status, String currentRound, String interviewerRemarks, Double offerPackage) {
        this.jobPosting = jobPosting;
        this.student = student;
        this.applyDate = applyDate != null ? applyDate : LocalDate.now();
        this.status = status != null ? status : "APPLIED";
        this.currentRound = currentRound != null ? currentRound : "Application Review";
        this.interviewerRemarks = interviewerRemarks;
        this.offerPackage = offerPackage;
    }

    @PrePersist
    protected void onCreate() {
        if (this.applyDate == null) {
            this.applyDate = LocalDate.now();
        }
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public JobPosting getJobPosting() {
        return jobPosting;
    }

    public void setJobPosting(JobPosting jobPosting) {
        this.jobPosting = jobPosting;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public LocalDate getApplyDate() {
        return applyDate;
    }

    public void setApplyDate(LocalDate applyDate) {
        this.applyDate = applyDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCurrentRound() {
        return currentRound;
    }

    public void setCurrentRound(String currentRound) {
        this.currentRound = currentRound;
    }

    public String getInterviewerRemarks() {
        return interviewerRemarks;
    }

    public void setInterviewerRemarks(String interviewerRemarks) {
        this.interviewerRemarks = interviewerRemarks;
    }

    public Double getOfferPackage() {
        return offerPackage;
    }

    public void setOfferPackage(Double offerPackage) {
        this.offerPackage = offerPackage;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

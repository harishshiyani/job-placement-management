package com.placement.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_postings")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class JobPosting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnoreProperties("jobPostings")
    private Company company;

    @NotBlank(message = "Job title is required")
    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "job_type", length = 50)
    private String jobType = "Full-Time"; // Full-Time, Internship, Contract

    @Column(length = 150)
    private String location;

    @NotNull(message = "CTC package is required")
    @Column(name = "ctc_package", nullable = false)
    private Double ctcPackage; // in LPA (Lakhs Per Annum) e.g., 12.5

    @Column(name = "ctc_formatted", length = 50)
    private String ctcFormatted; // e.g. "₹12.5 LPA"

    @Column(name = "min_cgpa")
    private Double minCgpa = 6.0;

    @Column(name = "eligible_branches", length = 255)
    private String eligibleBranches = "CSE, IT, ECE";

    @Column(name = "skills_required", columnDefinition = "TEXT")
    private String skillsRequired;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String responsibilities;

    @Column(length = 30)
    private String status = "OPEN"; // OPEN, CLOSED, UPCOMING

    @Column(name = "application_deadline")
    private LocalDate applicationDeadline;

    @Column(name = "drive_date")
    private LocalDate driveDate;

    @Column(name = "vacancies")
    private Integer vacancies = 10;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "jobPosting", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("jobPosting")
    private List<Application> applications = new ArrayList<>();

    public JobPosting() {
    }

    public JobPosting(Company company, String title, String jobType, String location, Double ctcPackage, String ctcFormatted, Double minCgpa, String eligibleBranches, String skillsRequired, String description, String responsibilities, String status, LocalDate applicationDeadline, LocalDate driveDate, Integer vacancies) {
        this.company = company;
        this.title = title;
        this.jobType = jobType;
        this.location = location;
        this.ctcPackage = ctcPackage;
        this.ctcFormatted = ctcFormatted != null ? ctcFormatted : ("₹" + ctcPackage + " LPA");
        this.minCgpa = minCgpa;
        this.eligibleBranches = eligibleBranches;
        this.skillsRequired = skillsRequired;
        this.description = description;
        this.responsibilities = responsibilities;
        this.status = status;
        this.applicationDeadline = applicationDeadline;
        this.driveDate = driveDate;
        this.vacancies = vacancies;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.ctcFormatted == null && this.ctcPackage != null) {
            this.ctcFormatted = "₹" + this.ctcPackage + " LPA";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (this.ctcPackage != null) {
            this.ctcFormatted = "₹" + this.ctcPackage + " LPA";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getCtcPackage() {
        return ctcPackage;
    }

    public void setCtcPackage(Double ctcPackage) {
        this.ctcPackage = ctcPackage;
        this.ctcFormatted = "₹" + ctcPackage + " LPA";
    }

    public String getCtcFormatted() {
        return ctcFormatted;
    }

    public void setCtcFormatted(String ctcFormatted) {
        this.ctcFormatted = ctcFormatted;
    }

    public Double getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(Double minCgpa) {
        this.minCgpa = minCgpa;
    }

    public String getEligibleBranches() {
        return eligibleBranches;
    }

    public void setEligibleBranches(String eligibleBranches) {
        this.eligibleBranches = eligibleBranches;
    }

    public String getSkillsRequired() {
        return skillsRequired;
    }

    public void setSkillsRequired(String skillsRequired) {
        this.skillsRequired = skillsRequired;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getResponsibilities() {
        return responsibilities;
    }

    public void setResponsibilities(String responsibilities) {
        this.responsibilities = responsibilities;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDate applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public LocalDate getDriveDate() {
        return driveDate;
    }

    public void setDriveDate(LocalDate driveDate) {
        this.driveDate = driveDate;
    }

    public Integer getVacancies() {
        return vacancies;
    }

    public void setVacancies(Integer vacancies) {
        this.vacancies = vacancies;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<Application> getApplications() {
        return applications;
    }

    public void setApplications(List<Application> applications) {
        this.applications = applications;
    }
}

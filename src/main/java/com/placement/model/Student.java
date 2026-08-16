package com.placement.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Roll number is required")
    @Column(name = "roll_number", nullable = false, unique = true, length = 50)
    private String rollNumber;

    @NotBlank(message = "Full name is required")
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 30)
    private String phone;

    @NotBlank(message = "Department is required")
    @Column(nullable = false, length = 100)
    private String department; // CSE, IT, ECE, EEE, MECH, CIVIL, etc.

    @NotNull(message = "Batch year is required")
    @Column(name = "batch_year", nullable = false)
    private Integer batchYear = 2026;

    @NotNull(message = "CGPA is required")
    @Column(nullable = false)
    private Double cgpa;

    @Column(columnDefinition = "TEXT")
    private String skills; // e.g. "Java, Spring Boot, MySQL, React, AWS"

    @Column(name = "resume_url", length = 500)
    private String resumeUrl;

    @Column(name = "placement_status", length = 50)
    private String placementStatus = "UNPLACED"; // UNPLACED, PLACED, IN_PROCESS

    @Column(name = "placed_company", length = 150)
    private String placedCompany;

    @Column(name = "placed_package")
    private Double placedPackage; // in LPA

    @Column(name = "linkedin_url", length = 255)
    private String linkedinUrl;

    @Column(name = "github_url", length = 255)
    private String githubUrl;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("student")
    private List<Application> applications = new ArrayList<>();

    public Student() {
    }

    public Student(String rollNumber, String fullName, String email, String phone, String department, Integer batchYear, Double cgpa, String skills, String resumeUrl, String placementStatus, String placedCompany, Double placedPackage, String linkedinUrl, String githubUrl, String avatarUrl) {
        this.rollNumber = rollNumber;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.batchYear = batchYear;
        this.cgpa = cgpa;
        this.skills = skills;
        this.resumeUrl = resumeUrl;
        this.placementStatus = placementStatus;
        this.placedCompany = placedCompany;
        this.placedPackage = placedPackage;
        this.linkedinUrl = linkedinUrl;
        this.githubUrl = githubUrl;
        this.avatarUrl = avatarUrl;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.avatarUrl == null || this.avatarUrl.trim().isEmpty()) {
            this.avatarUrl = "https://ui-avatars.com/api/?name=" + this.fullName.replace(" ", "+") + "&background=0D8ABC&color=fff";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getBatchYear() {
        return batchYear;
    }

    public void setBatchYear(Integer batchYear) {
        this.batchYear = batchYear;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public void setResumeUrl(String resumeUrl) {
        this.resumeUrl = resumeUrl;
    }

    public String getPlacementStatus() {
        return placementStatus;
    }

    public void setPlacementStatus(String placementStatus) {
        this.placementStatus = placementStatus;
    }

    public String getPlacedCompany() {
        return placedCompany;
    }

    public void setPlacedCompany(String placedCompany) {
        this.placedCompany = placedCompany;
    }

    public Double getPlacedPackage() {
        return placedPackage;
    }

    public void setPlacedPackage(Double placedPackage) {
        this.placedPackage = placedPackage;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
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

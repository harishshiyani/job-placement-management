package com.placement.service;

import com.placement.dto.ApplicationRequest;
import com.placement.dto.ApplicationStatusUpdateRequest;
import com.placement.exception.BadRequestException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Application;
import com.placement.model.JobPosting;
import com.placement.model.Student;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.JobPostingRepository;
import com.placement.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobPostingRepository jobPostingRepository;
    private final StudentRepository studentRepository;

    @Autowired
    public ApplicationService(ApplicationRepository applicationRepository,
                              JobPostingRepository jobPostingRepository,
                              StudentRepository studentRepository) {
        this.applicationRepository = applicationRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.studentRepository = studentRepository;
    }

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    public Application getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    public List<Application> searchAndFilter(Long jobId, Long studentId, String status) {
        return applicationRepository.searchAndFilter(jobId, studentId, status);
    }

    public List<Application> getApplicationsByJob(Long jobId) {
        return applicationRepository.findByJobPostingId(jobId);
    }

    public List<Application> getApplicationsByStudent(Long studentId) {
        return applicationRepository.findByStudentId(studentId);
    }

    @Transactional
    public Application apply(ApplicationRequest request) {
        JobPosting job = jobPostingRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job Posting not found with id: " + request.getJobId()));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.getStudentId()));

        if (applicationRepository.existsByJobPostingIdAndStudentId(job.getId(), student.getId())) {
            throw new BadRequestException("Student " + student.getFullName() + " has already applied for " + job.getTitle() + " at " + job.getCompany().getName());
        }

        // Check CGPA eligibility
        if (job.getMinCgpa() != null && student.getCgpa() != null && student.getCgpa() < job.getMinCgpa()) {
            throw new BadRequestException("Student CGPA (" + student.getCgpa() + ") does not meet the minimum requirement (" + job.getMinCgpa() + ") for this drive.");
        }

        Application application = new Application();
        application.setJobPosting(job);
        application.setStudent(student);
        application.setApplyDate(LocalDate.now());
        application.setStatus("APPLIED");
        application.setCurrentRound("Application Screening");
        application.setInterviewerRemarks(request.getInterviewerRemarks() != null ? request.getInterviewerRemarks() : "Application submitted");

        if ("UNPLACED".equalsIgnoreCase(student.getPlacementStatus())) {
            student.setPlacementStatus("IN_PROCESS");
            studentRepository.save(student);
        }

        return applicationRepository.save(application);
    }

    @Transactional
    public Application updateStatus(Long id, ApplicationStatusUpdateRequest request) {
        Application application = getApplicationById(id);
        String oldStatus = application.getStatus();
        String newStatus = request.getStatus().toUpperCase();

        application.setStatus(newStatus);
        if (request.getCurrentRound() != null && !request.getCurrentRound().trim().isEmpty()) {
            application.setCurrentRound(request.getCurrentRound());
        }
        if (request.getInterviewerRemarks() != null) {
            application.setInterviewerRemarks(request.getInterviewerRemarks());
        }
        if (request.getOfferPackage() != null) {
            application.setOfferPackage(request.getOfferPackage());
        }

        // Update Student status automatically if Selected/Placed
        Student student = application.getStudent();
        if ("SELECTED".equalsIgnoreCase(newStatus) || "PLACED".equalsIgnoreCase(newStatus)) {
            student.setPlacementStatus("PLACED");
            student.setPlacedCompany(application.getJobPosting().getCompany().getName());
            Double finalPackage = request.getOfferPackage() != null ? request.getOfferPackage() : application.getJobPosting().getCtcPackage();
            student.setPlacedPackage(finalPackage);
            studentRepository.save(student);
        } else if ("REJECTED".equalsIgnoreCase(newStatus)) {
            // Check if student has any other active applications
            List<Application> studentApps = applicationRepository.findByStudentId(student.getId());
            boolean hasOtherActive = studentApps.stream().anyMatch(a -> !a.getId().equals(id) && !"REJECTED".equalsIgnoreCase(a.getStatus()) && !"SELECTED".equalsIgnoreCase(a.getStatus()));
            if (!hasOtherActive && !"PLACED".equalsIgnoreCase(student.getPlacementStatus())) {
                student.setPlacementStatus("UNPLACED");
                studentRepository.save(student);
            }
        }

        return applicationRepository.save(application);
    }

    @Transactional
    public void deleteApplication(Long id) {
        Application application = getApplicationById(id);
        applicationRepository.delete(application);
    }
}

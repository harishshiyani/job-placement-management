package com.placement.service;

import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Company;
import com.placement.model.JobPosting;
import com.placement.repository.CompanyRepository;
import com.placement.repository.JobPostingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobPostingService {

    private final JobPostingRepository jobPostingRepository;
    private final CompanyRepository companyRepository;

    @Autowired
    public JobPostingService(JobPostingRepository jobPostingRepository, CompanyRepository companyRepository) {
        this.jobPostingRepository = jobPostingRepository;
        this.companyRepository = companyRepository;
    }

    public List<JobPosting> getAllJobs() {
        return jobPostingRepository.findAll();
    }

    public JobPosting getJobById(Long id) {
        return jobPostingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job Posting not found with id: " + id));
    }

    public List<JobPosting> searchAndFilterJobs(String keyword, String status, String jobType, Double minCgpa) {
        return jobPostingRepository.searchAndFilter(keyword, status, jobType, minCgpa);
    }

    public List<JobPosting> getJobsByCompany(Long companyId) {
        return jobPostingRepository.findByCompanyId(companyId);
    }

    @Transactional
    public JobPosting createJob(JobPosting jobPosting, Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
        jobPosting.setCompany(company);
        if (jobPosting.getCtcFormatted() == null && jobPosting.getCtcPackage() != null) {
            jobPosting.setCtcFormatted("₹" + jobPosting.getCtcPackage() + " LPA");
        }
        return jobPostingRepository.save(jobPosting);
    }

    @Transactional
    public JobPosting updateJob(Long id, JobPosting details, Long companyId) {
        JobPosting job = getJobById(id);
        if (companyId != null) {
            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
            job.setCompany(company);
        }
        job.setTitle(details.getTitle());
        job.setJobType(details.getJobType());
        job.setLocation(details.getLocation());
        job.setCtcPackage(details.getCtcPackage());
        job.setMinCgpa(details.getMinCgpa());
        job.setEligibleBranches(details.getEligibleBranches());
        job.setSkillsRequired(details.getSkillsRequired());
        job.setDescription(details.getDescription());
        job.setResponsibilities(details.getResponsibilities());
        job.setStatus(details.getStatus());
        job.setApplicationDeadline(details.getApplicationDeadline());
        job.setDriveDate(details.getDriveDate());
        job.setVacancies(details.getVacancies());
        return jobPostingRepository.save(job);
    }

    @Transactional
    public void deleteJob(Long id) {
        JobPosting job = getJobById(id);
        jobPostingRepository.delete(job);
    }
}

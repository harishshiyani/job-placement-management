package com.placement.repository;

import com.placement.model.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {

    List<JobPosting> findByStatusIgnoreCase(String status);

    List<JobPosting> findByCompanyId(Long companyId);

    List<JobPosting> findByJobTypeIgnoreCase(String jobType);

    @Query("SELECT j FROM JobPosting j WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(j.company.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(j.skillsRequired) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR :status = '' OR LOWER(j.status) = LOWER(:status)) AND " +
           "(:jobType IS NULL OR :jobType = '' OR LOWER(j.jobType) = LOWER(:jobType)) AND " +
           "(:minCgpa IS NULL OR j.minCgpa <= :minCgpa) " +
           "ORDER BY j.id DESC")
    List<JobPosting> searchAndFilter(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("jobType") String jobType,
            @Param("minCgpa") Double minCgpa
    );

    long countByStatusIgnoreCase(String status);

    @Query("SELECT AVG(j.ctcPackage) FROM JobPosting j WHERE j.ctcPackage IS NOT NULL")
    Double getAveragePackage();

    @Query("SELECT MAX(j.ctcPackage) FROM JobPosting j WHERE j.ctcPackage IS NOT NULL")
    Double getMaxPackage();
}

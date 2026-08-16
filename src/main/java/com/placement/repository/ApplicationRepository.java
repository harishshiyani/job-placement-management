package com.placement.repository;

import com.placement.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByJobPostingId(Long jobId);

    List<Application> findByStudentId(Long studentId);

    Optional<Application> findByJobPostingIdAndStudentId(Long jobId, Long studentId);

    boolean existsByJobPostingIdAndStudentId(Long jobId, Long studentId);

    List<Application> findByStatusIgnoreCase(String status);

    @Query("SELECT a FROM Application a WHERE " +
           "(:jobId IS NULL OR a.jobPosting.id = :jobId) AND " +
           "(:studentId IS NULL OR a.student.id = :studentId) AND " +
           "(:status IS NULL OR :status = '' OR LOWER(a.status) = LOWER(:status)) " +
           "ORDER BY a.id DESC")
    List<Application> searchAndFilter(
            @Param("jobId") Long jobId,
            @Param("studentId") Long studentId,
            @Param("status") String status
    );

    long countByStatusIgnoreCase(String status);

    @Query("SELECT a.status, COUNT(a) FROM Application a GROUP BY a.status")
    List<Object[]> countGroupedByStatus();
}

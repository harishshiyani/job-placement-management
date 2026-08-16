package com.placement.repository;

import com.placement.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByRollNumber(String rollNumber);

    Optional<Student> findByEmail(String email);

    List<Student> findByDepartmentIgnoreCase(String department);

    List<Student> findByPlacementStatusIgnoreCase(String placementStatus);

    @Query("SELECT s FROM Student s WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(s.skills) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:department IS NULL OR :department = '' OR LOWER(s.department) = LOWER(:department)) AND " +
           "(:status IS NULL OR :status = '' OR LOWER(s.placementStatus) = LOWER(:status)) AND " +
           "(:minCgpa IS NULL OR s.cgpa >= :minCgpa) " +
           "ORDER BY s.id DESC")
    List<Student> searchAndFilter(
            @Param("keyword") String keyword,
            @Param("department") String department,
            @Param("status") String status,
            @Param("minCgpa") Double minCgpa
    );

    long countByPlacementStatusIgnoreCase(String status);

    @Query("SELECT s.department, COUNT(s), SUM(CASE WHEN LOWER(s.placementStatus) = 'placed' THEN 1 ELSE 0 END) FROM Student s GROUP BY s.department")
    List<Object[]> getDepartmentPlacementStats();

    @Query("SELECT AVG(s.placedPackage) FROM Student s WHERE s.placedPackage IS NOT NULL AND LOWER(s.placementStatus) = 'placed'")
    Double getAveragePlacedSalary();

    @Query("SELECT MAX(s.placedPackage) FROM Student s WHERE s.placedPackage IS NOT NULL AND LOWER(s.placementStatus) = 'placed'")
    Double getHighestPlacedSalary();
}

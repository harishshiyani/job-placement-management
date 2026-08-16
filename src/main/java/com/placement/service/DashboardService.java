package com.placement.service;

import com.placement.dto.DashboardStatsDto;
import com.placement.model.Application;
import com.placement.model.JobPosting;
import com.placement.model.Student;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.CompanyRepository;
import com.placement.repository.JobPostingRepository;
import com.placement.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final StudentRepository studentRepository;
    private final JobPostingRepository jobPostingRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;

    @Autowired
    public DashboardService(StudentRepository studentRepository,
                            JobPostingRepository jobPostingRepository,
                            CompanyRepository companyRepository,
                            ApplicationRepository applicationRepository) {
        this.studentRepository = studentRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
    }

    public DashboardStatsDto getDashboardStatistics() {
        DashboardStatsDto dto = new DashboardStatsDto();

        long totalStudents = studentRepository.count();
        long placedStudents = studentRepository.countByPlacementStatusIgnoreCase("PLACED");
        long inProcessStudents = studentRepository.countByPlacementStatusIgnoreCase("IN_PROCESS");
        long unplacedStudents = studentRepository.countByPlacementStatusIgnoreCase("UNPLACED");

        dto.setTotalStudents(totalStudents);
        dto.setPlacedStudents(placedStudents);
        dto.setInProcessStudents(inProcessStudents);
        dto.setUnplacedStudents(unplacedStudents);

        double placementRate = 0.0;
        if (totalStudents > 0) {
            placementRate = BigDecimal.valueOf((double) placedStudents * 100.0 / totalStudents)
                    .setScale(1, RoundingMode.HALF_UP).doubleValue();
        }
        dto.setPlacementRate(placementRate);

        dto.setTotalCompanies(companyRepository.count());
        dto.setTotalJobs(jobPostingRepository.count());
        dto.setActiveDrives(jobPostingRepository.countByStatusIgnoreCase("OPEN"));
        dto.setTotalApplications(applicationRepository.count());

        Double avgPlacedSalary = studentRepository.getAveragePlacedSalary();
        if (avgPlacedSalary == null) {
            avgPlacedSalary = jobPostingRepository.getAveragePackage();
        }
        dto.setAveragePackage(avgPlacedSalary != null ? BigDecimal.valueOf(avgPlacedSalary).setScale(1, RoundingMode.HALF_UP).doubleValue() : 0.0);

        Double maxSalary = studentRepository.getHighestPlacedSalary();
        if (maxSalary == null) {
            maxSalary = jobPostingRepository.getMaxPackage();
        }
        dto.setHighestPackage(maxSalary != null ? BigDecimal.valueOf(maxSalary).setScale(1, RoundingMode.HALF_UP).doubleValue() : 0.0);

        // Department Breakdown
        List<Object[]> deptRows = studentRepository.getDepartmentPlacementStats();
        List<DashboardStatsDto.DepartmentStat> deptStats = new ArrayList<>();
        for (Object[] row : deptRows) {
            String dept = (String) row[0];
            long total = ((Number) row[1]).longValue();
            long placed = ((Number) row[2]).longValue();
            double pct = total > 0 ? BigDecimal.valueOf((double) placed * 100.0 / total).setScale(1, RoundingMode.HALF_UP).doubleValue() : 0.0;
            deptStats.add(new DashboardStatsDto.DepartmentStat(dept, total, placed, pct));
        }
        dto.setDepartmentStats(deptStats);

        // Application Pipeline Funnel
        List<Object[]> statusRows = applicationRepository.countGroupedByStatus();
        Map<String, Long> pipeline = new LinkedHashMap<>();
        pipeline.put("APPLIED", 0L);
        pipeline.put("SHORTLISTED", 0L);
        pipeline.put("ONLINE_ASSESSMENT", 0L);
        pipeline.put("TECHNICAL_INTERVIEW", 0L);
        pipeline.put("HR_INTERVIEW", 0L);
        pipeline.put("SELECTED", 0L);
        pipeline.put("REJECTED", 0L);

        for (Object[] row : statusRows) {
            String status = (String) row[0];
            long count = ((Number) row[1]).longValue();
            pipeline.put(status.toUpperCase(), count);
        }
        dto.setApplicationPipeline(pipeline);

        // Recent Placed Students (Limit 5)
        List<Student> placedList = studentRepository.findByPlacementStatusIgnoreCase("PLACED")
                .stream().limit(6).collect(Collectors.toList());
        dto.setRecentPlacedStudents(new ArrayList<>(placedList));

        // Upcoming / Active Drives
        List<JobPosting> openDrives = jobPostingRepository.findByStatusIgnoreCase("OPEN")
                .stream().limit(5).collect(Collectors.toList());
        dto.setUpcomingDrives(new ArrayList<>(openDrives));

        return dto;
    }
}

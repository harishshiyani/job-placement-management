package com.placement.dto;

import java.util.List;
import java.util.Map;

public class DashboardStatsDto {

    private long totalStudents;
    private long placedStudents;
    private long inProcessStudents;
    private long unplacedStudents;
    private double placementRate; // e.g. 84.5%

    private long totalCompanies;
    private long totalJobs;
    private long activeDrives;
    private long totalApplications;

    private double averagePackage;
    private double highestPackage;

    private List<DepartmentStat> departmentStats;
    private Map<String, Long> applicationPipeline;
    private List<Object> recentPlacedStudents;
    private List<Object> upcomingDrives;

    public static class DepartmentStat {
        private String department;
        private long total;
        private long placed;
        private double percentage;

        public DepartmentStat() {}

        public DepartmentStat(String department, long total, long placed, double percentage) {
            this.department = department;
            this.total = total;
            this.placed = placed;
            this.percentage = percentage;
        }

        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public long getPlaced() { return placed; }
        public void setPlaced(long placed) { this.placed = placed; }
        public double getPercentage() { return percentage; }
        public void setPercentage(double percentage) { this.percentage = percentage; }
    }

    public DashboardStatsDto() {
    }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getPlacedStudents() { return placedStudents; }
    public void setPlacedStudents(long placedStudents) { this.placedStudents = placedStudents; }

    public long getInProcessStudents() { return inProcessStudents; }
    public void setInProcessStudents(long inProcessStudents) { this.inProcessStudents = inProcessStudents; }

    public long getUnplacedStudents() { return unplacedStudents; }
    public void setUnplacedStudents(long unplacedStudents) { this.unplacedStudents = unplacedStudents; }

    public double getPlacementRate() { return placementRate; }
    public void setPlacementRate(double placementRate) { this.placementRate = placementRate; }

    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }

    public long getTotalJobs() { return totalJobs; }
    public void setTotalJobs(long totalJobs) { this.totalJobs = totalJobs; }

    public long getActiveDrives() { return activeDrives; }
    public void setActiveDrives(long activeDrives) { this.activeDrives = activeDrives; }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public double getAveragePackage() { return averagePackage; }
    public void setAveragePackage(double averagePackage) { this.averagePackage = averagePackage; }

    public double getHighestPackage() { return highestPackage; }
    public void setHighestPackage(double highestPackage) { this.highestPackage = highestPackage; }

    public List<DepartmentStat> getDepartmentStats() { return departmentStats; }
    public void setDepartmentStats(List<DepartmentStat> departmentStats) { this.departmentStats = departmentStats; }

    public Map<String, Long> getApplicationPipeline() { return applicationPipeline; }
    public void setApplicationPipeline(Map<String, Long> applicationPipeline) { this.applicationPipeline = applicationPipeline; }

    public List<Object> getRecentPlacedStudents() { return recentPlacedStudents; }
    public void setRecentPlacedStudents(List<Object> recentPlacedStudents) { this.recentPlacedStudents = recentPlacedStudents; }

    public List<Object> getUpcomingDrives() { return upcomingDrives; }
    public void setUpcomingDrives(List<Object> upcomingDrives) { this.upcomingDrives = upcomingDrives; }
}

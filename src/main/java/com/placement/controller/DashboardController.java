package com.placement.controller;

import com.placement.dto.ApiResponse;
import com.placement.dto.DashboardStatsDto;
import com.placement.service.DashboardService;
import com.placement.service.DataSeeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;
    private final DataSeeder dataSeeder;

    @Autowired
    public DashboardController(DashboardService dashboardService, DataSeeder dataSeeder) {
        this.dashboardService = dashboardService;
        this.dataSeeder = dataSeeder;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getStats() {
        DashboardStatsDto stats = dashboardService.getDashboardStatistics();
        return ResponseEntity.ok(ApiResponse.success("Dashboard metrics retrieved successfully", stats));
    }

    @PostMapping("/reset-demo-data")
    public ResponseEntity<ApiResponse<String>> resetDemoData() {
        dataSeeder.seedAllData();
        return ResponseEntity.ok(ApiResponse.success("Demo placement data reset and initialized successfully", "Data reseeded"));
    }
}

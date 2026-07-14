package com.example.attendance.controller;

import com.example.attendance.controller.dto.LeaveSummaryResponse;
import com.example.attendance.controller.dto.TodayDashboardResponse;
import com.example.attendance.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/today")
    public ResponseEntity<TodayDashboardResponse> today() {
        return ResponseEntity.ok(dashboardService.getTodayDashboard());
    }

    @GetMapping("/leave-summary")
    public ResponseEntity<LeaveSummaryResponse> leaveSummary(@RequestParam int fiscalYear) {
        return ResponseEntity.ok(dashboardService.getLeaveSummary(fiscalYear));
    }
}

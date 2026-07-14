package com.example.attendance.service;

import com.example.attendance.controller.dto.LeaveSummaryResponse;
import com.example.attendance.controller.dto.TodayDashboardResponse;

public interface DashboardService {

    TodayDashboardResponse getTodayDashboard();

    LeaveSummaryResponse getLeaveSummary(int fiscalYear);
}

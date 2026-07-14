package com.example.attendance.controller;

import com.example.attendance.controller.dto.MonthlyAttendanceResponse;
import com.example.attendance.service.MonthlyAttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/working-time")
public class MonthlyAttendanceController {

    private final MonthlyAttendanceService monthlyAttendanceService;

    public MonthlyAttendanceController(MonthlyAttendanceService monthlyAttendanceService) {
        this.monthlyAttendanceService = monthlyAttendanceService;
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlyAttendanceResponse> getMonthly(
            Authentication auth,
            @RequestParam int year,
            @RequestParam int month) {
        Long employeeId = Long.parseLong(auth.getName());
        MonthlyAttendanceResponse response = monthlyAttendanceService.getMonthlyAttendance(employeeId, year, month);
        return ResponseEntity.ok(response);
    }
}

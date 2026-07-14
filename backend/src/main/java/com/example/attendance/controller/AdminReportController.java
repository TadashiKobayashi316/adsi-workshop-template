package com.example.attendance.controller;

import com.example.attendance.service.MonthlyAttendanceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final MonthlyAttendanceService monthlyAttendanceService;

    public AdminReportController(MonthlyAttendanceService monthlyAttendanceService) {
        this.monthlyAttendanceService = monthlyAttendanceService;
    }

    @GetMapping("/attendance")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam Long employeeId) {
        String csv = monthlyAttendanceService.generateCsv(employeeId, year, month);
        String filename = String.format("attendance_%d_%02d.csv", year, month);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}

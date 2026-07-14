package com.example.attendance.controller;

import com.example.attendance.controller.dto.WorkingTimeResponse;
import com.example.attendance.service.WorkingTimeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/working-time")
public class WorkingTimeController {

    private final WorkingTimeService workingTimeService;

    public WorkingTimeController(WorkingTimeService workingTimeService) {
        this.workingTimeService = workingTimeService;
    }

    @GetMapping
    public ResponseEntity<WorkingTimeResponse> getDaily(
            Authentication auth,
            @RequestParam LocalDate date) {
        WorkingTimeResponse response = workingTimeService.calculateDaily(employeeId(auth), date);
        return ResponseEntity.ok(response);
    }

    private Long employeeId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }
}

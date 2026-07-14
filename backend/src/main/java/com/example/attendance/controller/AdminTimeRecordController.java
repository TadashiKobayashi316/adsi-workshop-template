package com.example.attendance.controller;

import com.example.attendance.controller.dto.DailyTimeRecordsResponse;
import com.example.attendance.controller.dto.TimeRecordResponse;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.service.TimeRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/time-records")
public class AdminTimeRecordController {

    private final TimeRecordService timeRecordService;

    public AdminTimeRecordController(TimeRecordService timeRecordService) {
        this.timeRecordService = timeRecordService;
    }

    @GetMapping
    public ResponseEntity<DailyTimeRecordsResponse> getRecords(
            @RequestParam Long employeeId,
            @RequestParam LocalDate date) {
        List<TimeRecord> records = timeRecordService.getRecords(employeeId, date);
        List<TimeRecordResponse> responses = records.stream()
                .map(TimeRecordResponse::from)
                .toList();
        return ResponseEntity.ok(new DailyTimeRecordsResponse(date, responses));
    }
}

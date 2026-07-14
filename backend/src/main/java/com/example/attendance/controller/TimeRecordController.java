package com.example.attendance.controller;

import com.example.attendance.controller.dto.DailyTimeRecordsResponse;
import com.example.attendance.controller.dto.TimeRecordResponse;
import com.example.attendance.controller.dto.TimeRecordUpdateRequest;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.service.TimeRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/time-records")
public class TimeRecordController {

    private final TimeRecordService timeRecordService;

    public TimeRecordController(TimeRecordService timeRecordService) {
        this.timeRecordService = timeRecordService;
    }

    @PostMapping("/clock-in")
    public ResponseEntity<TimeRecordResponse> clockIn(Authentication auth) {
        TimeRecord record = timeRecordService.clockIn(employeeId(auth), LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(TimeRecordResponse.from(record));
    }

    @PostMapping("/clock-out")
    public ResponseEntity<TimeRecordResponse> clockOut(Authentication auth) {
        TimeRecord record = timeRecordService.clockOut(employeeId(auth), LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(TimeRecordResponse.from(record));
    }

    @GetMapping
    public ResponseEntity<DailyTimeRecordsResponse> getRecords(
            Authentication auth,
            @RequestParam LocalDate date) {
        List<TimeRecord> records = timeRecordService.getRecords(employeeId(auth), date);
        List<TimeRecordResponse> responses = records.stream()
                .map(TimeRecordResponse::from)
                .toList();
        return ResponseEntity.ok(new DailyTimeRecordsResponse(date, responses));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TimeRecordResponse> updateRecord(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody TimeRecordUpdateRequest request) {
        TimeRecord record = timeRecordService.updateRecord(
                id, employeeId(auth), request.clockTime(), request.note(), request.version());
        return ResponseEntity.ok(TimeRecordResponse.from(record));
    }

    private Long employeeId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }
}

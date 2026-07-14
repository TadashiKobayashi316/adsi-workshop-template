package com.example.attendance.service;

import com.example.attendance.domain.model.TimeRecord;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface TimeRecordService {

    TimeRecord clockIn(Long employeeId, LocalDateTime clockTime);

    TimeRecord clockOut(Long employeeId, LocalDateTime clockTime);

    List<TimeRecord> getRecords(Long employeeId, LocalDate date);

    TimeRecord updateRecord(Long recordId, Long employeeId, LocalDateTime newClockTime, String note, Long version);
}

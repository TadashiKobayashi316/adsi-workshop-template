package com.example.attendance.service.impl;

import com.example.attendance.controller.dto.WorkingTimeResponse;
import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.domain.repository.TimeRecordRepository;
import com.example.attendance.service.WorkingTimeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class WorkingTimeServiceImpl implements WorkingTimeService {

    private static final int REGULAR_MINUTES = 480;
    private static final LocalTime BREAK_START = LocalTime.of(12, 0);
    private static final LocalTime BREAK_END = LocalTime.of(13, 0);
    private static final LocalTime NIGHT_START = LocalTime.of(22, 0);
    private static final LocalTime NIGHT_END = LocalTime.of(5, 0);

    private final TimeRecordRepository timeRecordRepository;

    public WorkingTimeServiceImpl(TimeRecordRepository timeRecordRepository) {
        this.timeRecordRepository = timeRecordRepository;
    }

    @Override
    public WorkingTimeResponse calculateDaily(Long employeeId, LocalDate date) {
        List<TimeRecord> records = timeRecordRepository
                .findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date);

        int grossMinutes = 0;
        int breakMinutes = 0;
        int nightMinutes = 0;

        for (int i = 0; i < records.size() - 1; i += 2) {
            TimeRecord clockIn = records.get(i);
            if (clockIn.getClockType() != ClockType.CLOCK_IN) continue;
            if (i + 1 >= records.size()) break;

            TimeRecord clockOut = records.get(i + 1);
            if (clockOut.getClockType() != ClockType.CLOCK_OUT) continue;

            LocalDateTime start = clockIn.getClockTime();
            LocalDateTime end = clockOut.getClockTime();

            int pairMinutes = (int) Duration.between(start, end).toMinutes();
            grossMinutes += pairMinutes;

            breakMinutes += calculateBreakOverlap(start, end);
            nightMinutes += calculateNightOverlap(start, end);
        }

        int totalMinutes = grossMinutes - breakMinutes;
        int overtimeMinutes = Math.max(0, totalMinutes - REGULAR_MINUTES);
        int regularMinutes = totalMinutes - overtimeMinutes;

        return new WorkingTimeResponse(
                date, totalMinutes, regularMinutes, overtimeMinutes, nightMinutes, breakMinutes);
    }

    private int calculateBreakOverlap(LocalDateTime start, LocalDateTime end) {
        LocalDateTime breakStart = start.toLocalDate().atTime(BREAK_START);
        LocalDateTime breakEnd = start.toLocalDate().atTime(BREAK_END);

        LocalDateTime overlapStart = start.isAfter(breakStart) ? start : breakStart;
        LocalDateTime overlapEnd = end.isBefore(breakEnd) ? end : breakEnd;

        if (overlapStart.isBefore(overlapEnd)) {
            return (int) Duration.between(overlapStart, overlapEnd).toMinutes();
        }
        return 0;
    }

    private int calculateNightOverlap(LocalDateTime start, LocalDateTime end) {
        LocalDateTime nightStart = start.toLocalDate().atTime(NIGHT_START);
        LocalDateTime nightEnd = start.toLocalDate().plusDays(1).atTime(NIGHT_END);

        LocalDateTime overlapStart = start.isAfter(nightStart) ? start : nightStart;
        LocalDateTime overlapEnd = end.isBefore(nightEnd) ? end : nightEnd;

        if (overlapStart.isBefore(overlapEnd) && !overlapStart.isBefore(nightStart)) {
            return (int) Duration.between(overlapStart, overlapEnd).toMinutes();
        }
        return 0;
    }
}

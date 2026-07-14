package com.example.attendance.service;

import com.example.attendance.controller.dto.WorkingTimeResponse;
import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.domain.repository.TimeRecordRepository;
import com.example.attendance.service.impl.WorkingTimeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkingTimeServiceTest {

    @Mock
    private TimeRecordRepository timeRecordRepository;

    private WorkingTimeService workingTimeService;

    @BeforeEach
    void setUp() {
        workingTimeService = new WorkingTimeServiceImpl(timeRecordRepository);
    }

    @Test
    @DisplayName("通常勤務 9:00-18:00 → 実労働480分、休憩60分、残業0分")
    void calculate_normalWorkday_returns480Minutes() {
        Long employeeId = 1L;
        LocalDate date = LocalDate.of(2026, 7, 14);
        List<TimeRecord> records = List.of(
                buildRecord(employeeId, ClockType.CLOCK_IN, date.atTime(9, 0)),
                buildRecord(employeeId, ClockType.CLOCK_OUT, date.atTime(18, 0))
        );
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date))
                .thenReturn(records);

        WorkingTimeResponse result = workingTimeService.calculateDaily(employeeId, date);

        assertThat(result.totalMinutes()).isEqualTo(480);
        assertThat(result.breakMinutes()).isEqualTo(60);
        assertThat(result.regularMinutes()).isEqualTo(480);
        assertThat(result.overtimeMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("残業あり 9:00-20:00 → 実労働600分、残業120分")
    void calculate_overtime_returnsOvertimeMinutes() {
        Long employeeId = 1L;
        LocalDate date = LocalDate.of(2026, 7, 14);
        List<TimeRecord> records = List.of(
                buildRecord(employeeId, ClockType.CLOCK_IN, date.atTime(9, 0)),
                buildRecord(employeeId, ClockType.CLOCK_OUT, date.atTime(20, 0))
        );
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date))
                .thenReturn(records);

        WorkingTimeResponse result = workingTimeService.calculateDaily(employeeId, date);

        assertThat(result.totalMinutes()).isEqualTo(600);
        assertThat(result.overtimeMinutes()).isEqualTo(120);
    }

    @Test
    @DisplayName("中抜け 9-12, 13-18 → 休憩控除なし(12-13は勤務外)、実労働480分")
    void calculate_midDayBreak_correctlyCalculates() {
        Long employeeId = 1L;
        LocalDate date = LocalDate.of(2026, 7, 14);
        List<TimeRecord> records = List.of(
                buildRecord(employeeId, ClockType.CLOCK_IN, date.atTime(9, 0)),
                buildRecord(employeeId, ClockType.CLOCK_OUT, date.atTime(12, 0)),
                buildRecord(employeeId, ClockType.CLOCK_IN, date.atTime(13, 0)),
                buildRecord(employeeId, ClockType.CLOCK_OUT, date.atTime(18, 0))
        );
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date))
                .thenReturn(records);

        WorkingTimeResponse result = workingTimeService.calculateDaily(employeeId, date);

        assertThat(result.totalMinutes()).isEqualTo(480);
        assertThat(result.breakMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("深夜勤務 18:00-23:00 → 深夜60分(22:00-23:00)")
    void calculate_nightWork_returnsNightMinutes() {
        Long employeeId = 1L;
        LocalDate date = LocalDate.of(2026, 7, 14);
        List<TimeRecord> records = List.of(
                buildRecord(employeeId, ClockType.CLOCK_IN, date.atTime(18, 0)),
                buildRecord(employeeId, ClockType.CLOCK_OUT, date.atTime(23, 0))
        );
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date))
                .thenReturn(records);

        WorkingTimeResponse result = workingTimeService.calculateDaily(employeeId, date);

        assertThat(result.nightOvertimeMinutes()).isEqualTo(60);
    }

    @Test
    @DisplayName("休憩控除: 10:00-14:00 → 12-13の1時間が控除される")
    void calculate_spanningLunch_deductsBreak() {
        Long employeeId = 1L;
        LocalDate date = LocalDate.of(2026, 7, 14);
        List<TimeRecord> records = List.of(
                buildRecord(employeeId, ClockType.CLOCK_IN, date.atTime(10, 0)),
                buildRecord(employeeId, ClockType.CLOCK_OUT, date.atTime(14, 0))
        );
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date))
                .thenReturn(records);

        WorkingTimeResponse result = workingTimeService.calculateDaily(employeeId, date);

        assertThat(result.breakMinutes()).isEqualTo(60);
        assertThat(result.totalMinutes()).isEqualTo(180);
    }

    private TimeRecord buildRecord(Long employeeId, ClockType type, LocalDateTime time) {
        return TimeRecord.builder()
                .employeeId(employeeId)
                .clockType(type)
                .clockTime(time)
                .recordDate(time.toLocalDate())
                .build();
    }
}

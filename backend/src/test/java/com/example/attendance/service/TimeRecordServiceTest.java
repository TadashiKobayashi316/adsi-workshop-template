package com.example.attendance.service;

import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.domain.repository.TimeRecordRepository;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.service.impl.TimeRecordServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeRecordServiceTest {

    @Mock
    private TimeRecordRepository timeRecordRepository;

    private TimeRecordService timeRecordService;

    @BeforeEach
    void setUp() {
        timeRecordService = new TimeRecordServiceImpl(timeRecordRepository);
    }

    @Test
    @DisplayName("出勤打刻: 当日未打刻 → CLOCK_IN が記録される")
    void clockIn_noRecordsToday_createsClockIn() {
        Long employeeId = 1L;
        LocalDateTime now = LocalDateTime.of(2026, 7, 14, 9, 0);
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, now.toLocalDate()))
                .thenReturn(List.of());
        when(timeRecordRepository.save(any(TimeRecord.class)))
                .thenAnswer(inv -> {
                    TimeRecord r = inv.getArgument(0);
                    r.setId(1L);
                    return r;
                });

        TimeRecord result = timeRecordService.clockIn(employeeId, now);

        assertThat(result.getClockType()).isEqualTo(ClockType.CLOCK_IN);
        assertThat(result.getClockTime()).isEqualTo(now);
        assertThat(result.getRecordDate()).isEqualTo(now.toLocalDate());
    }

    @Test
    @DisplayName("退勤打刻: 出勤済み → CLOCK_OUT が記録される")
    void clockOut_afterClockIn_createsClockOut() {
        Long employeeId = 1L;
        LocalDateTime now = LocalDateTime.of(2026, 7, 14, 18, 0);
        TimeRecord existing = TimeRecord.builder()
                .id(1L).employeeId(employeeId).clockType(ClockType.CLOCK_IN)
                .clockTime(LocalDateTime.of(2026, 7, 14, 9, 0))
                .recordDate(now.toLocalDate()).build();
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, now.toLocalDate()))
                .thenReturn(List.of(existing));
        when(timeRecordRepository.save(any(TimeRecord.class)))
                .thenAnswer(inv -> {
                    TimeRecord r = inv.getArgument(0);
                    r.setId(2L);
                    return r;
                });

        TimeRecord result = timeRecordService.clockOut(employeeId, now);

        assertThat(result.getClockType()).isEqualTo(ClockType.CLOCK_OUT);
        assertThat(result.getClockTime()).isEqualTo(now);
    }

    @Test
    @DisplayName("出勤中に出勤 → ALREADY_CLOCKED_IN エラー")
    void clockIn_alreadyClockedIn_throwsException() {
        Long employeeId = 1L;
        LocalDateTime now = LocalDateTime.of(2026, 7, 14, 10, 0);
        TimeRecord existing = TimeRecord.builder()
                .id(1L).employeeId(employeeId).clockType(ClockType.CLOCK_IN)
                .clockTime(LocalDateTime.of(2026, 7, 14, 9, 0))
                .recordDate(now.toLocalDate()).build();
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, now.toLocalDate()))
                .thenReturn(List.of(existing));

        assertThatThrownBy(() -> timeRecordService.clockIn(employeeId, now))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", "ALREADY_CLOCKED_IN");
    }

    @Test
    @DisplayName("未出勤で退勤 → NOT_CLOCKED_IN エラー")
    void clockOut_notClockedIn_throwsException() {
        Long employeeId = 1L;
        LocalDateTime now = LocalDateTime.of(2026, 7, 14, 18, 0);
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, now.toLocalDate()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> timeRecordService.clockOut(employeeId, now))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", "NOT_CLOCKED_IN");
    }

    @Test
    @DisplayName("中抜け後に再出勤 → 2回目の CLOCK_IN が記録される")
    void clockIn_afterClockOutMidDay_createsSecondClockIn() {
        Long employeeId = 1L;
        LocalDateTime now = LocalDateTime.of(2026, 7, 14, 13, 0);
        List<TimeRecord> existing = List.of(
                TimeRecord.builder().id(1L).employeeId(employeeId).clockType(ClockType.CLOCK_IN)
                        .clockTime(LocalDateTime.of(2026, 7, 14, 9, 0)).recordDate(now.toLocalDate()).build(),
                TimeRecord.builder().id(2L).employeeId(employeeId).clockType(ClockType.CLOCK_OUT)
                        .clockTime(LocalDateTime.of(2026, 7, 14, 12, 0)).recordDate(now.toLocalDate()).build()
        );
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, now.toLocalDate()))
                .thenReturn(existing);
        when(timeRecordRepository.save(any(TimeRecord.class)))
                .thenAnswer(inv -> {
                    TimeRecord r = inv.getArgument(0);
                    r.setId(3L);
                    return r;
                });

        TimeRecord result = timeRecordService.clockIn(employeeId, now);

        assertThat(result.getClockType()).isEqualTo(ClockType.CLOCK_IN);
    }

    @Test
    @DisplayName("打刻修正: 本人 → 時刻が更新される")
    void updateRecord_ownRecord_updatesClockTime() {
        Long employeeId = 1L;
        Long recordId = 1L;
        LocalDateTime newTime = LocalDateTime.of(2026, 7, 14, 9, 5);
        TimeRecord existing = TimeRecord.builder()
                .id(recordId).employeeId(employeeId).clockType(ClockType.CLOCK_IN)
                .clockTime(LocalDateTime.of(2026, 7, 14, 9, 0))
                .recordDate(LocalDate.of(2026, 7, 14)).version(0L).build();
        when(timeRecordRepository.findById(recordId)).thenReturn(Optional.of(existing));
        when(timeRecordRepository.save(any(TimeRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        TimeRecord result = timeRecordService.updateRecord(recordId, employeeId, newTime, "修正", 0L);

        assertThat(result.getClockTime()).isEqualTo(newTime);
        assertThat(result.getNote()).isEqualTo("修正");
    }

    @Test
    @DisplayName("打刻修正: 他人のレコード → 権限エラー")
    void updateRecord_otherEmployeeRecord_throwsException() {
        Long employeeId = 1L;
        Long otherEmployeeId = 2L;
        Long recordId = 1L;
        TimeRecord existing = TimeRecord.builder()
                .id(recordId).employeeId(otherEmployeeId).clockType(ClockType.CLOCK_IN)
                .clockTime(LocalDateTime.of(2026, 7, 14, 9, 0))
                .recordDate(LocalDate.of(2026, 7, 14)).version(0L).build();
        when(timeRecordRepository.findById(recordId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> timeRecordService.updateRecord(recordId, employeeId,
                LocalDateTime.of(2026, 7, 14, 9, 5), "修正", 0L))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", "FORBIDDEN");
    }
}

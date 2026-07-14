package com.example.attendance.service;

import com.example.attendance.controller.dto.MonthlyAttendanceResponse;
import com.example.attendance.controller.dto.WorkingTimeResponse;
import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.enums.LeaveStatus;
import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.LeaveRequest;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.domain.repository.LeaveRequestRepository;
import com.example.attendance.domain.repository.TimeRecordRepository;
import com.example.attendance.service.impl.MonthlyAttendanceServiceImpl;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MonthlyAttendanceServiceTest {

    @Mock
    private WorkingTimeService workingTimeService;

    @Mock
    private TimeRecordRepository timeRecordRepository;

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    private MonthlyAttendanceService monthlyAttendanceService;

    @BeforeEach
    void setUp() {
        monthlyAttendanceService = new MonthlyAttendanceServiceImpl(
                workingTimeService, timeRecordRepository, leaveRequestRepository);

        lenient().when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(any(), any()))
                .thenReturn(List.of());
        lenient().when(workingTimeService.calculateDaily(any(), any()))
                .thenAnswer(inv -> new WorkingTimeResponse(inv.getArgument(1), 0, 0, 0, 0, 0));
        lenient().when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(any(), any(), any()))
                .thenReturn(List.of());
    }

    @Test
    @DisplayName("月次集計: 出勤日の勤務時間が正しく合算される")
    void getMonthly_normalDays_aggregatesCorrectly() {
        Long employeeId = 1L;
        LocalDate date1 = LocalDate.of(2026, 7, 1);
        LocalDate date2 = LocalDate.of(2026, 7, 2);

        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date1))
                .thenReturn(List.of(
                        buildRecord(employeeId, ClockType.CLOCK_IN, date1.atTime(9, 0)),
                        buildRecord(employeeId, ClockType.CLOCK_OUT, date1.atTime(18, 0))
                ));
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date2))
                .thenReturn(List.of(
                        buildRecord(employeeId, ClockType.CLOCK_IN, date2.atTime(9, 0)),
                        buildRecord(employeeId, ClockType.CLOCK_OUT, date2.atTime(20, 0))
                ));

        when(workingTimeService.calculateDaily(employeeId, date1))
                .thenReturn(new WorkingTimeResponse(date1, 480, 480, 0, 0, 60));
        when(workingTimeService.calculateDaily(employeeId, date2))
                .thenReturn(new WorkingTimeResponse(date2, 600, 480, 120, 0, 60));

        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(
                eq(employeeId), any(), any())).thenReturn(List.of());

        MonthlyAttendanceResponse result = monthlyAttendanceService.getMonthlyAttendance(employeeId, 2026, 7);

        assertThat(result.summary().totalMinutes()).isEqualTo(1080);
        assertThat(result.summary().totalOvertimeMinutes()).isEqualTo(120);
        assertThat(result.summary().presentDays()).isEqualTo(2);
    }

    @Test
    @DisplayName("月次集計: 休暇日は休暇種別のステータスで表示される")
    void getMonthly_leaveDay_showsLeaveStatus() {
        Long employeeId = 1L;
        LocalDate leaveDate = LocalDate.of(2026, 7, 3);

        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(employeeId), any()))
                .thenReturn(List.of());
        when(workingTimeService.calculateDaily(eq(employeeId), any()))
                .thenReturn(new WorkingTimeResponse(leaveDate, 0, 0, 0, 0, 0));

        LeaveRequest leave = LeaveRequest.builder()
                .employeeId(employeeId).leaveType(LeaveType.PAID_FULL)
                .leaveDate(leaveDate).status(LeaveStatus.APPROVED).build();
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(
                eq(employeeId), any(), any())).thenReturn(List.of(leave));

        MonthlyAttendanceResponse result = monthlyAttendanceService.getMonthlyAttendance(employeeId, 2026, 7);

        var dayRow = result.days().stream()
                .filter(d -> d.date().equals(leaveDate)).findFirst().orElseThrow();
        assertThat(dayRow.status()).isEqualTo("PAID_FULL");
        assertThat(result.summary().leaveDays()).isEqualTo(1);
    }

    @Test
    @DisplayName("月次集計: 打刻なし日は totalMinutes=0")
    void getMonthly_noRecords_zeroMinutes() {
        Long employeeId = 1L;
        LocalDate date = LocalDate.of(2026, 7, 5);

        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(employeeId), any()))
                .thenReturn(List.of());
        when(workingTimeService.calculateDaily(eq(employeeId), any()))
                .thenReturn(new WorkingTimeResponse(date, 0, 0, 0, 0, 0));
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(
                eq(employeeId), any(), any())).thenReturn(List.of());

        MonthlyAttendanceResponse result = monthlyAttendanceService.getMonthlyAttendance(employeeId, 2026, 7);

        var dayRow = result.days().stream()
                .filter(d -> d.date().equals(date)).findFirst().orElseThrow();
        assertThat(dayRow.totalMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("月合計サマリ: 勤務日数・合計時間・残業が正しい")
    void getMonthly_summary_correctTotals() {
        Long employeeId = 1L;
        LocalDate date1 = LocalDate.of(2026, 7, 1);
        LocalDate date2 = LocalDate.of(2026, 7, 2);
        LocalDate date3 = LocalDate.of(2026, 7, 3);

        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date1))
                .thenReturn(List.of(buildRecord(employeeId, ClockType.CLOCK_IN, date1.atTime(9, 0))));
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date2))
                .thenReturn(List.of(buildRecord(employeeId, ClockType.CLOCK_IN, date2.atTime(9, 0))));
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(employeeId), eq(date3)))
                .thenReturn(List.of());

        when(workingTimeService.calculateDaily(employeeId, date1))
                .thenReturn(new WorkingTimeResponse(date1, 480, 480, 0, 0, 60));
        when(workingTimeService.calculateDaily(employeeId, date2))
                .thenReturn(new WorkingTimeResponse(date2, 540, 480, 60, 30, 60));
        when(workingTimeService.calculateDaily(eq(employeeId), eq(date3)))
                .thenReturn(new WorkingTimeResponse(date3, 0, 0, 0, 0, 0));

        LeaveRequest leave = LeaveRequest.builder()
                .employeeId(employeeId).leaveType(LeaveType.PAID_FULL)
                .leaveDate(date3).status(LeaveStatus.APPROVED).build();
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(
                eq(employeeId), any(), any())).thenReturn(List.of(leave));

        MonthlyAttendanceResponse result = monthlyAttendanceService.getMonthlyAttendance(employeeId, 2026, 7);

        assertThat(result.summary().presentDays()).isEqualTo(2);
        assertThat(result.summary().leaveDays()).isEqualTo(1);
        assertThat(result.summary().totalMinutes()).isEqualTo(1020);
        assertThat(result.summary().totalOvertimeMinutes()).isEqualTo(60);
        assertThat(result.summary().totalNightOvertimeMinutes()).isEqualTo(30);
    }

    @Test
    @DisplayName("CSV出力: ヘッダー行+データ行の形式が正しい")
    void generateCsv_correctFormat() {
        Long employeeId = 1L;

        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(employeeId), any()))
                .thenReturn(List.of());
        when(workingTimeService.calculateDaily(eq(employeeId), any()))
                .thenReturn(new WorkingTimeResponse(LocalDate.of(2026, 7, 1), 0, 0, 0, 0, 0));
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(
                eq(employeeId), any(), any())).thenReturn(List.of());

        String csv = monthlyAttendanceService.generateCsv(employeeId, 2026, 7);

        assertThat(csv).startsWith("日付,出勤,退勤,勤務時間(分),残業(分),ステータス");
        assertThat(csv).contains("2026-07-01");
    }

    @Test
    @DisplayName("CSV出力: 出勤データがある日は時刻が含まれる")
    void generateCsv_withRecords_includesTimes() {
        Long employeeId = 1L;
        LocalDate date = LocalDate.of(2026, 7, 1);

        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date))
                .thenReturn(List.of(
                        buildRecord(employeeId, ClockType.CLOCK_IN, date.atTime(9, 0)),
                        buildRecord(employeeId, ClockType.CLOCK_OUT, date.atTime(18, 0))
                ));
        when(workingTimeService.calculateDaily(employeeId, date))
                .thenReturn(new WorkingTimeResponse(date, 480, 480, 0, 0, 60));

        String csv = monthlyAttendanceService.generateCsv(employeeId, 2026, 7);

        assertThat(csv).contains("2026-07-01,09:00,18:00,480,0,PRESENT");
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

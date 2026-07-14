package com.example.attendance.service;

import com.example.attendance.controller.dto.LeaveSummaryResponse;
import com.example.attendance.controller.dto.TodayDashboardResponse;
import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.enums.LeaveStatus;
import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.Employee;
import com.example.attendance.domain.model.LeaveBalance;
import com.example.attendance.domain.model.LeaveRequest;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.repository.EmployeeRepository;
import com.example.attendance.domain.repository.LeaveBalanceRepository;
import com.example.attendance.domain.repository.LeaveRequestRepository;
import com.example.attendance.domain.repository.TimeRecordRepository;
import com.example.attendance.service.impl.DashboardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private TimeRecordRepository timeRecordRepository;
    @Mock
    private LeaveRequestRepository leaveRequestRepository;
    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;

    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        dashboardService = new DashboardServiceImpl(
                employeeRepository, timeRecordRepository, leaveRequestRepository, leaveBalanceRepository);
    }

    @Test
    @DisplayName("出勤済み社員 → PRESENT")
    void getTodayDashboard_clockedIn_showsPresent() {
        Employee emp = Employee.builder().id(1L).name("田中太郎").role(Role.EMPLOYEE).active(true).build();
        when(employeeRepository.findAll()).thenReturn(List.of(emp));
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(1L), any()))
                .thenReturn(List.of(TimeRecord.builder().clockType(ClockType.CLOCK_IN)
                        .clockTime(LocalDateTime.now().withHour(9).withMinute(0)).build()));
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(eq(1L), any(), any()))
                .thenReturn(List.of());

        TodayDashboardResponse result = dashboardService.getTodayDashboard();

        assertThat(result.employees().get(0).status()).isEqualTo("PRESENT");
        assertThat(result.summary().get("present")).isEqualTo(1);
    }

    @Test
    @DisplayName("休暇中社員 → ON_LEAVE")
    void getTodayDashboard_onLeave_showsOnLeave() {
        Employee emp = Employee.builder().id(2L).name("鈴木花子").role(Role.EMPLOYEE).active(true).build();
        when(employeeRepository.findAll()).thenReturn(List.of(emp));
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(2L), any()))
                .thenReturn(List.of());
        LeaveRequest leave = LeaveRequest.builder()
                .employeeId(2L).leaveType(LeaveType.PAID_FULL).status(LeaveStatus.APPROVED)
                .leaveDate(LocalDate.now()).build();
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(eq(2L), any(), any()))
                .thenReturn(List.of(leave));

        TodayDashboardResponse result = dashboardService.getTodayDashboard();

        assertThat(result.employees().get(0).status()).isEqualTo("ON_LEAVE");
        assertThat(result.employees().get(0).leaveType()).isEqualTo("PAID_FULL");
        assertThat(result.summary().get("onLeave")).isEqualTo(1);
    }

    @Test
    @DisplayName("未出勤社員 → ABSENT")
    void getTodayDashboard_noRecords_showsAbsent() {
        Employee emp = Employee.builder().id(3L).name("佐藤次郎").role(Role.EMPLOYEE).active(true).build();
        when(employeeRepository.findAll()).thenReturn(List.of(emp));
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(3L), any()))
                .thenReturn(List.of());
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(eq(3L), any(), any()))
                .thenReturn(List.of());

        TodayDashboardResponse result = dashboardService.getTodayDashboard();

        assertThat(result.employees().get(0).status()).isEqualTo("ABSENT");
        assertThat(result.summary().get("absent")).isEqualTo(1);
    }

    @Test
    @DisplayName("サマリ集計: total/present/absent/onLeave が正しい")
    void getTodayDashboard_summary_correctCounts() {
        List<Employee> employees = List.of(
                Employee.builder().id(1L).name("A").role(Role.EMPLOYEE).active(true).build(),
                Employee.builder().id(2L).name("B").role(Role.EMPLOYEE).active(true).build(),
                Employee.builder().id(3L).name("C").role(Role.EMPLOYEE).active(true).build()
        );
        when(employeeRepository.findAll()).thenReturn(employees);
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(1L), any()))
                .thenReturn(List.of(TimeRecord.builder().clockType(ClockType.CLOCK_IN)
                        .clockTime(LocalDateTime.now().withHour(9).withMinute(0)).build()));
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(2L), any()))
                .thenReturn(List.of());
        when(timeRecordRepository.findByEmployeeIdAndRecordDateOrderByClockTimeAsc(eq(3L), any()))
                .thenReturn(List.of());
        LeaveRequest leave = LeaveRequest.builder()
                .employeeId(2L).leaveType(LeaveType.SPECIAL).status(LeaveStatus.APPROVED)
                .leaveDate(LocalDate.now()).build();
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(eq(1L), any(), any()))
                .thenReturn(List.of());
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(eq(2L), any(), any()))
                .thenReturn(List.of(leave));
        when(leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(eq(3L), any(), any()))
                .thenReturn(List.of());

        TodayDashboardResponse result = dashboardService.getTodayDashboard();

        assertThat(result.summary().get("total")).isEqualTo(3);
        assertThat(result.summary().get("present")).isEqualTo(1);
        assertThat(result.summary().get("onLeave")).isEqualTo(1);
        assertThat(result.summary().get("absent")).isEqualTo(1);
    }

    @Test
    @DisplayName("休暇取得状況: 全社員の有給・特別休暇サマリが正しい")
    void getLeaveSummary_returnsCorrectData() {
        Employee emp = Employee.builder().id(1L).name("田中太郎").role(Role.EMPLOYEE).active(true).build();
        when(employeeRepository.findAll()).thenReturn(List.of(emp));
        when(leaveBalanceRepository.findByEmployeeIdAndFiscalYear(1L, 2026)).thenReturn(List.of(
                LeaveBalance.builder().employeeId(1L).leaveType(LeaveType.PAID_FULL)
                        .totalDays(new BigDecimal("20.0")).usedDays(new BigDecimal("5.0"))
                        .carriedOverDays(BigDecimal.ZERO).build(),
                LeaveBalance.builder().employeeId(1L).leaveType(LeaveType.SPECIAL)
                        .totalDays(new BigDecimal("5.0")).usedDays(new BigDecimal("1.0"))
                        .carriedOverDays(BigDecimal.ZERO).build()
        ));

        LeaveSummaryResponse result = dashboardService.getLeaveSummary(2026);

        assertThat(result.employees()).hasSize(1);
        assertThat(result.employees().get(0).paidLeave().get("used")).isEqualByComparingTo(new BigDecimal("5.0"));
        assertThat(result.employees().get(0).specialLeave().get("remaining")).isEqualByComparingTo(new BigDecimal("4.0"));
    }
}

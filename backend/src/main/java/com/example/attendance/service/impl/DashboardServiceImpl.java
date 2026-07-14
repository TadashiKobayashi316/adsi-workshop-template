package com.example.attendance.service.impl;

import com.example.attendance.controller.dto.*;
import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.enums.LeaveStatus;
import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.Employee;
import com.example.attendance.domain.model.LeaveBalance;
import com.example.attendance.domain.model.LeaveRequest;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.domain.repository.EmployeeRepository;
import com.example.attendance.domain.repository.LeaveBalanceRepository;
import com.example.attendance.domain.repository.LeaveRequestRepository;
import com.example.attendance.domain.repository.TimeRecordRepository;
import com.example.attendance.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final EmployeeRepository employeeRepository;
    private final TimeRecordRepository timeRecordRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;

    public DashboardServiceImpl(EmployeeRepository employeeRepository,
                                TimeRecordRepository timeRecordRepository,
                                LeaveRequestRepository leaveRequestRepository,
                                LeaveBalanceRepository leaveBalanceRepository) {
        this.employeeRepository = employeeRepository;
        this.timeRecordRepository = timeRecordRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
    }

    @Override
    public TodayDashboardResponse getTodayDashboard() {
        LocalDate today = LocalDate.now();
        List<Employee> allEmployees = employeeRepository.findAll().stream()
                .filter(Employee::isActive).toList();

        List<EmployeeAttendanceStatus> statuses = new ArrayList<>();
        int present = 0, absent = 0, onLeave = 0;

        for (Employee emp : allEmployees) {
            List<TimeRecord> records = timeRecordRepository
                    .findByEmployeeIdAndRecordDateOrderByClockTimeAsc(emp.getId(), today);
            List<LeaveRequest> leaves = leaveRequestRepository
                    .findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(emp.getId(), today, today)
                    .stream().filter(r -> r.getStatus() == LeaveStatus.APPROVED).toList();

            if (!records.isEmpty()) {
                String clockIn = records.stream()
                        .filter(r -> r.getClockType() == ClockType.CLOCK_IN)
                        .findFirst()
                        .map(r -> r.getClockTime().format(TIME_FORMAT))
                        .orElse(null);
                statuses.add(new EmployeeAttendanceStatus(emp.getId(), emp.getName(), "PRESENT", clockIn, null));
                present++;
            } else if (!leaves.isEmpty()) {
                String leaveType = leaves.get(0).getLeaveType().name();
                statuses.add(new EmployeeAttendanceStatus(emp.getId(), emp.getName(), "ON_LEAVE", null, leaveType));
                onLeave++;
            } else {
                statuses.add(new EmployeeAttendanceStatus(emp.getId(), emp.getName(), "ABSENT", null, null));
                absent++;
            }
        }

        Map<String, Integer> summary = Map.of(
                "total", allEmployees.size(),
                "present", present,
                "absent", absent,
                "onLeave", onLeave);

        return new TodayDashboardResponse(today, summary, statuses);
    }

    @Override
    public LeaveSummaryResponse getLeaveSummary(int fiscalYear) {
        List<Employee> allEmployees = employeeRepository.findAll().stream()
                .filter(Employee::isActive).toList();

        List<EmployeeLeaveSummary> summaries = new ArrayList<>();

        for (Employee emp : allEmployees) {
            List<LeaveBalance> balances = leaveBalanceRepository
                    .findByEmployeeIdAndFiscalYear(emp.getId(), fiscalYear);

            Map<String, BigDecimal> paidLeave = Map.of(
                    "total", BigDecimal.ZERO, "used", BigDecimal.ZERO, "remaining", BigDecimal.ZERO);
            Map<String, BigDecimal> specialLeave = Map.of(
                    "total", BigDecimal.ZERO, "used", BigDecimal.ZERO, "remaining", BigDecimal.ZERO);

            for (LeaveBalance b : balances) {
                if (b.getLeaveType() == LeaveType.PAID_FULL) {
                    paidLeave = Map.of("total", b.getTotalDays(), "used", b.getUsedDays(),
                            "remaining", b.getRemainingDays());
                } else if (b.getLeaveType() == LeaveType.SPECIAL) {
                    specialLeave = Map.of("total", b.getTotalDays(), "used", b.getUsedDays(),
                            "remaining", b.getRemainingDays());
                }
            }

            summaries.add(new EmployeeLeaveSummary(emp.getId(), emp.getName(), paidLeave, specialLeave));
        }

        return new LeaveSummaryResponse(fiscalYear, summaries);
    }
}

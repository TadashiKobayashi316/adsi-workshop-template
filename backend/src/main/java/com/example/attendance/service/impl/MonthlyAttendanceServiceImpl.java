package com.example.attendance.service.impl;

import com.example.attendance.controller.dto.*;
import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.enums.LeaveStatus;
import com.example.attendance.domain.model.LeaveRequest;
import com.example.attendance.domain.model.TimeRecord;
import com.example.attendance.domain.repository.LeaveRequestRepository;
import com.example.attendance.domain.repository.TimeRecordRepository;
import com.example.attendance.service.MonthlyAttendanceService;
import com.example.attendance.service.WorkingTimeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MonthlyAttendanceServiceImpl implements MonthlyAttendanceService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final WorkingTimeService workingTimeService;
    private final TimeRecordRepository timeRecordRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public MonthlyAttendanceServiceImpl(WorkingTimeService workingTimeService,
                                        TimeRecordRepository timeRecordRepository,
                                        LeaveRequestRepository leaveRequestRepository) {
        this.workingTimeService = workingTimeService;
        this.timeRecordRepository = timeRecordRepository;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    @Override
    public MonthlyAttendanceResponse getMonthlyAttendance(Long employeeId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        Map<LocalDate, LeaveRequest> leaveMap = leaveRequestRepository
                .findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(employeeId, startDate, endDate)
                .stream()
                .filter(r -> r.getStatus() == LeaveStatus.APPROVED)
                .collect(Collectors.toMap(LeaveRequest::getLeaveDate, r -> r, (a, b) -> a));

        List<DailyAttendanceRow> days = new ArrayList<>();
        int totalMinutes = 0;
        int totalOvertime = 0;
        int totalNight = 0;
        int presentDays = 0;
        int leaveDays = 0;

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            List<TimeRecord> records = timeRecordRepository
                    .findByEmployeeIdAndRecordDateOrderByClockTimeAsc(employeeId, date);
            WorkingTimeResponse wt = workingTimeService.calculateDaily(employeeId, date);

            String clockIn = null;
            String clockOut = null;
            if (!records.isEmpty()) {
                clockIn = records.stream()
                        .filter(r -> r.getClockType() == ClockType.CLOCK_IN)
                        .findFirst()
                        .map(r -> r.getClockTime().format(TIME_FORMAT))
                        .orElse(null);
                clockOut = records.stream()
                        .filter(r -> r.getClockType() == ClockType.CLOCK_OUT)
                        .reduce((a, b) -> b)
                        .map(r -> r.getClockTime().format(TIME_FORMAT))
                        .orElse(null);
            }

            String status;
            LeaveRequest leave = leaveMap.get(date);
            if (leave != null) {
                status = leave.getLeaveType().name();
                leaveDays++;
            } else if (wt.totalMinutes() > 0) {
                status = "PRESENT";
                presentDays++;
            } else {
                status = "ABSENT";
            }

            totalMinutes += wt.totalMinutes();
            totalOvertime += wt.overtimeMinutes();
            totalNight += wt.nightOvertimeMinutes();

            days.add(new DailyAttendanceRow(date, clockIn, clockOut,
                    wt.totalMinutes(), wt.overtimeMinutes(), status));
        }

        int totalWorkingDays = presentDays + leaveDays;
        MonthlySummary summary = new MonthlySummary(
                totalWorkingDays, presentDays, leaveDays,
                totalMinutes, totalOvertime, totalNight);

        return new MonthlyAttendanceResponse(year, month, days, summary);
    }

    @Override
    public String generateCsv(Long employeeId, int year, int month) {
        MonthlyAttendanceResponse data = getMonthlyAttendance(employeeId, year, month);
        StringBuilder sb = new StringBuilder();
        sb.append("日付,出勤,退勤,勤務時間(分),残業(分),ステータス\n");
        for (DailyAttendanceRow row : data.days()) {
            sb.append(row.date())
                    .append(",").append(row.clockIn() != null ? row.clockIn() : "")
                    .append(",").append(row.clockOut() != null ? row.clockOut() : "")
                    .append(",").append(row.totalMinutes())
                    .append(",").append(row.overtimeMinutes())
                    .append(",").append(row.status())
                    .append("\n");
        }
        return sb.toString();
    }
}

package com.example.attendance.service;

import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.LeaveBalance;
import com.example.attendance.domain.model.LeaveRequest;

import java.time.LocalDate;
import java.util.List;

public interface LeaveService {

    LeaveRequest requestLeave(Long employeeId, LeaveType leaveType, LocalDate leaveDate, String reason);

    LeaveRequest approveLeave(Long requestId, Long approverId);

    LeaveRequest rejectLeave(Long requestId, Long approverId, String reason);

    List<LeaveRequest> getMyRequests(Long employeeId, int year, int month);

    List<LeaveRequest> getPendingRequests();

    List<LeaveBalance> getBalances(Long employeeId, int fiscalYear);

    LeaveBalance carryOverPaidLeave(Long employeeId, int fromYear, int toYear);

    LeaveBalance createSpecialLeaveBalance(Long employeeId, int fiscalYear);

    LeaveBalance grantCompensatoryLeave(Long employeeId, int fiscalYear);
}

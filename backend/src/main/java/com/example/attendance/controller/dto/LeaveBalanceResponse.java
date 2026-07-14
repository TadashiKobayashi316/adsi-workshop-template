package com.example.attendance.controller.dto;

import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.LeaveBalance;

import java.math.BigDecimal;

public record LeaveBalanceResponse(
        LeaveType leaveType,
        BigDecimal totalDays,
        BigDecimal usedDays,
        BigDecimal remainingDays
) {
    public static LeaveBalanceResponse from(LeaveBalance entity) {
        return new LeaveBalanceResponse(
                entity.getLeaveType(),
                entity.getTotalDays(),
                entity.getUsedDays(),
                entity.getRemainingDays()
        );
    }
}

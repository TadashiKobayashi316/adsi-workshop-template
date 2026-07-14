package com.example.attendance.controller.dto;

import com.example.attendance.domain.enums.LeaveStatus;
import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.LeaveRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        LeaveType leaveType,
        LocalDate leaveDate,
        LeaveStatus status,
        String reason,
        LocalDateTime createdAt
) {
    public static LeaveRequestResponse from(LeaveRequest entity) {
        return new LeaveRequestResponse(
                entity.getId(),
                entity.getEmployeeId(),
                entity.getLeaveType(),
                entity.getLeaveDate(),
                entity.getStatus(),
                entity.getReason(),
                entity.getCreatedAt()
        );
    }
}

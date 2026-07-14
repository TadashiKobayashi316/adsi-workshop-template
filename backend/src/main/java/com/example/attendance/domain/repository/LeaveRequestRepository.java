package com.example.attendance.domain.repository;

import com.example.attendance.domain.enums.LeaveStatus;
import com.example.attendance.domain.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(
            Long employeeId, LocalDate startDate, LocalDate endDate);

    List<LeaveRequest> findByStatusOrderByCreatedAtAsc(LeaveStatus status);
}

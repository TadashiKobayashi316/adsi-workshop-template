package com.example.attendance.domain.repository;

import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByEmployeeIdAndFiscalYear(Long employeeId, int fiscalYear);

    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeAndFiscalYear(
            Long employeeId, LeaveType leaveType, int fiscalYear);
}

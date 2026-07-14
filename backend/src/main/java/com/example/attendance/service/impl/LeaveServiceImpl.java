package com.example.attendance.service.impl;

import com.example.attendance.domain.enums.LeaveStatus;
import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.LeaveBalance;
import com.example.attendance.domain.model.LeaveRequest;
import com.example.attendance.domain.repository.LeaveBalanceRepository;
import com.example.attendance.domain.repository.LeaveRequestRepository;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.service.LeaveService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class LeaveServiceImpl implements LeaveService {

    private static final BigDecimal MAX_CARRY_OVER = new BigDecimal("5.0");
    private static final BigDecimal ANNUAL_PAID_DAYS = new BigDecimal("20.0");
    private static final BigDecimal ANNUAL_SPECIAL_DAYS = new BigDecimal("5.0");
    private static final BigDecimal HALF_DAY = new BigDecimal("0.5");

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;

    public LeaveServiceImpl(LeaveRequestRepository leaveRequestRepository,
                            LeaveBalanceRepository leaveBalanceRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
    }

    @Override
    public LeaveRequest requestLeave(Long employeeId, LeaveType leaveType, LocalDate leaveDate, String reason) {
        BigDecimal consumeDays = resolveConsumeDays(leaveType);
        LeaveBalance balance = findBalance(employeeId, leaveType, leaveDate);

        if (balance.getRemainingDays().compareTo(consumeDays) < 0) {
            throw new BusinessException("INSUFFICIENT_BALANCE", "休暇残日数が不足しています");
        }

        LeaveRequest request = LeaveRequest.builder()
                .employeeId(employeeId)
                .leaveType(leaveType)
                .leaveDate(leaveDate)
                .status(LeaveStatus.PENDING)
                .reason(reason)
                .build();

        return leaveRequestRepository.save(request);
    }

    @Override
    public LeaveRequest approveLeave(Long requestId, Long approverId) {
        LeaveRequest request = findRequestById(requestId);
        BigDecimal consumeDays = resolveConsumeDays(request.getLeaveType());
        LeaveBalance balance = findBalance(request.getEmployeeId(), request.getLeaveType(), request.getLeaveDate());

        balance.setUsedDays(balance.getUsedDays().add(consumeDays));
        leaveBalanceRepository.save(balance);

        request.setStatus(LeaveStatus.APPROVED);
        request.setApprovedBy(approverId);
        request.setApprovedAt(LocalDateTime.now());

        return leaveRequestRepository.save(request);
    }

    @Override
    public LeaveRequest rejectLeave(Long requestId, Long approverId, String reason) {
        LeaveRequest request = findRequestById(requestId);
        request.setStatus(LeaveStatus.REJECTED);
        request.setApprovedBy(approverId);
        request.setApprovedAt(LocalDateTime.now());
        request.setReason(reason);
        return leaveRequestRepository.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequest> getMyRequests(Long employeeId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        return leaveRequestRepository.findByEmployeeIdAndLeaveDateBetweenOrderByLeaveDateAsc(
                employeeId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequest> getPendingRequests() {
        return leaveRequestRepository.findByStatusOrderByCreatedAtAsc(LeaveStatus.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveBalance> getBalances(Long employeeId, int fiscalYear) {
        return leaveBalanceRepository.findByEmployeeIdAndFiscalYear(employeeId, fiscalYear);
    }

    @Override
    public LeaveBalance carryOverPaidLeave(Long employeeId, int fromYear, int toYear) {
        LeaveBalance prevBalance = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.PAID_FULL, fromYear)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "前年度の有給データが見つかりません"));

        BigDecimal remaining = prevBalance.getRemainingDays();
        BigDecimal carryOver = remaining.min(MAX_CARRY_OVER);
        BigDecimal newTotal = ANNUAL_PAID_DAYS.add(carryOver);

        LeaveBalance newBalance = LeaveBalance.builder()
                .employeeId(employeeId)
                .leaveType(LeaveType.PAID_FULL)
                .fiscalYear(toYear)
                .totalDays(newTotal)
                .usedDays(BigDecimal.ZERO)
                .carriedOverDays(carryOver)
                .build();

        return leaveBalanceRepository.save(newBalance);
    }

    @Override
    public LeaveBalance createSpecialLeaveBalance(Long employeeId, int fiscalYear) {
        LeaveBalance balance = LeaveBalance.builder()
                .employeeId(employeeId)
                .leaveType(LeaveType.SPECIAL)
                .fiscalYear(fiscalYear)
                .totalDays(ANNUAL_SPECIAL_DAYS)
                .usedDays(BigDecimal.ZERO)
                .carriedOverDays(BigDecimal.ZERO)
                .build();

        return leaveBalanceRepository.save(balance);
    }

    @Override
    public LeaveBalance grantCompensatoryLeave(Long employeeId, int fiscalYear) {
        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.COMPENSATORY, fiscalYear)
                .orElse(LeaveBalance.builder()
                        .employeeId(employeeId)
                        .leaveType(LeaveType.COMPENSATORY)
                        .fiscalYear(fiscalYear)
                        .totalDays(BigDecimal.ZERO)
                        .usedDays(BigDecimal.ZERO)
                        .carriedOverDays(BigDecimal.ZERO)
                        .build());

        balance.setTotalDays(balance.getTotalDays().add(BigDecimal.ONE));
        return leaveBalanceRepository.save(balance);
    }

    private LeaveBalance findBalance(Long employeeId, LeaveType leaveType, LocalDate date) {
        int fiscalYear = resolveFiscalYear(date);
        LeaveType balanceType = resolveBalanceType(leaveType);
        return leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, balanceType, fiscalYear)
                .orElseThrow(() -> new BusinessException("INSUFFICIENT_BALANCE", "休暇残日数が不足しています"));
    }

    private LeaveRequest findRequestById(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "休暇申請が見つかりません"));
    }

    private int resolveFiscalYear(LocalDate date) {
        return date.getMonthValue() >= 4 ? date.getYear() : date.getYear() - 1;
    }

    private LeaveType resolveBalanceType(LeaveType leaveType) {
        return switch (leaveType) {
            case PAID_FULL, PAID_AM, PAID_PM -> LeaveType.PAID_FULL;
            case SPECIAL -> LeaveType.SPECIAL;
            case COMPENSATORY -> LeaveType.COMPENSATORY;
        };
    }

    private BigDecimal resolveConsumeDays(LeaveType leaveType) {
        return switch (leaveType) {
            case PAID_AM, PAID_PM -> HALF_DAY;
            default -> BigDecimal.ONE;
        };
    }
}

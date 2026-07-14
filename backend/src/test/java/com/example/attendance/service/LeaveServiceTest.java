package com.example.attendance.service;

import com.example.attendance.domain.enums.LeaveStatus;
import com.example.attendance.domain.enums.LeaveType;
import com.example.attendance.domain.model.LeaveBalance;
import com.example.attendance.domain.model.LeaveRequest;
import com.example.attendance.domain.repository.LeaveBalanceRepository;
import com.example.attendance.domain.repository.LeaveRequestRepository;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.service.impl.LeaveServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;

    private LeaveService leaveService;

    @BeforeEach
    void setUp() {
        leaveService = new LeaveServiceImpl(leaveRequestRepository, leaveBalanceRepository);
    }

    @Test
    @DisplayName("休暇申請: 有給全休 → PENDING で記録される")
    void requestLeave_paidFull_createsPending() {
        Long employeeId = 1L;
        LeaveBalance balance = buildBalance(employeeId, LeaveType.PAID_FULL, new BigDecimal("20.0"), new BigDecimal("3.0"));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.PAID_FULL, 2026))
                .thenReturn(Optional.of(balance));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(inv -> { LeaveRequest r = inv.getArgument(0); r.setId(1L); return r; });

        LeaveRequest result = leaveService.requestLeave(employeeId, LeaveType.PAID_FULL,
                LocalDate.of(2026, 7, 20), "私用のため");

        assertThat(result.getStatus()).isEqualTo(LeaveStatus.PENDING);
        assertThat(result.getLeaveType()).isEqualTo(LeaveType.PAID_FULL);
    }

    @Test
    @DisplayName("休暇申請: 残日数不足 → INSUFFICIENT_BALANCE エラー")
    void requestLeave_insufficientBalance_throwsException() {
        Long employeeId = 1L;
        LeaveBalance balance = buildBalance(employeeId, LeaveType.PAID_FULL, new BigDecimal("20.0"), new BigDecimal("20.0"));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.PAID_FULL, 2026))
                .thenReturn(Optional.of(balance));

        assertThatThrownBy(() -> leaveService.requestLeave(employeeId, LeaveType.PAID_FULL,
                LocalDate.of(2026, 7, 20), "私用"))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", "INSUFFICIENT_BALANCE");
    }

    @Test
    @DisplayName("休暇申請: 遡及（過去日） → 正常に申請可能")
    void requestLeave_pastDate_succeeds() {
        Long employeeId = 1L;
        LeaveBalance balance = buildBalance(employeeId, LeaveType.PAID_FULL, new BigDecimal("20.0"), new BigDecimal("0"));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.PAID_FULL, 2026))
                .thenReturn(Optional.of(balance));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(inv -> { LeaveRequest r = inv.getArgument(0); r.setId(1L); return r; });

        LeaveRequest result = leaveService.requestLeave(employeeId, LeaveType.PAID_FULL,
                LocalDate.of(2026, 6, 1), "急病のため事後申請");

        assertThat(result.getLeaveDate()).isEqualTo(LocalDate.of(2026, 6, 1));
    }

    @Test
    @DisplayName("休暇申請: 半休 → 0.5日で残日数チェック")
    void requestLeave_halfDay_checks05() {
        Long employeeId = 1L;
        LeaveBalance balance = buildBalance(employeeId, LeaveType.PAID_FULL, new BigDecimal("20.0"), new BigDecimal("19.5"));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.PAID_FULL, 2026))
                .thenReturn(Optional.of(balance));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(inv -> { LeaveRequest r = inv.getArgument(0); r.setId(1L); return r; });

        LeaveRequest result = leaveService.requestLeave(employeeId, LeaveType.PAID_AM,
                LocalDate.of(2026, 7, 20), "通院");

        assertThat(result.getLeaveType()).isEqualTo(LeaveType.PAID_AM);
    }

    @Test
    @DisplayName("休暇承認 → status=APPROVED、used_days 加算")
    void approveLeave_updatesStatusAndBalance() {
        Long approverId = 2L;
        LeaveRequest request = LeaveRequest.builder()
                .id(1L).employeeId(1L).leaveType(LeaveType.PAID_FULL)
                .leaveDate(LocalDate.of(2026, 7, 20)).status(LeaveStatus.PENDING).build();
        LeaveBalance balance = buildBalance(1L, LeaveType.PAID_FULL, new BigDecimal("20.0"), new BigDecimal("3.0"));

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndFiscalYear(1L, LeaveType.PAID_FULL, 2026))
                .thenReturn(Optional.of(balance));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(leaveBalanceRepository.save(any(LeaveBalance.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequest result = leaveService.approveLeave(1L, approverId);

        assertThat(result.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(balance.getUsedDays()).isEqualByComparingTo(new BigDecimal("4.0"));
    }

    @Test
    @DisplayName("休暇却下 → status=REJECTED、used_days 変動なし")
    void rejectLeave_updatesStatusOnly() {
        Long approverId = 2L;
        LeaveRequest request = LeaveRequest.builder()
                .id(1L).employeeId(1L).leaveType(LeaveType.PAID_FULL)
                .leaveDate(LocalDate.of(2026, 7, 20)).status(LeaveStatus.PENDING).build();

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequest result = leaveService.rejectLeave(1L, approverId, "業務都合");

        assertThat(result.getStatus()).isEqualTo(LeaveStatus.REJECTED);
    }

    @Test
    @DisplayName("有給繰越: 残5日以内 → 全額繰り越し")
    void carryOverLeave_under5_carriesAll() {
        Long employeeId = 1L;
        LeaveBalance prevYear = buildBalance(employeeId, LeaveType.PAID_FULL, new BigDecimal("20.0"), new BigDecimal("17.0"));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.PAID_FULL, 2025))
                .thenReturn(Optional.of(prevYear));
        when(leaveBalanceRepository.save(any(LeaveBalance.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveBalance newYear = leaveService.carryOverPaidLeave(employeeId, 2025, 2026);

        assertThat(newYear.getCarriedOverDays()).isEqualByComparingTo(new BigDecimal("3.0"));
        assertThat(newYear.getTotalDays()).isEqualByComparingTo(new BigDecimal("23.0"));
    }

    @Test
    @DisplayName("有給繰越: 残8日 → 最大5日で切り捨て")
    void carryOverLeave_over5_capsAt5() {
        Long employeeId = 1L;
        LeaveBalance prevYear = buildBalance(employeeId, LeaveType.PAID_FULL, new BigDecimal("20.0"), new BigDecimal("12.0"));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.PAID_FULL, 2025))
                .thenReturn(Optional.of(prevYear));
        when(leaveBalanceRepository.save(any(LeaveBalance.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveBalance newYear = leaveService.carryOverPaidLeave(employeeId, 2025, 2026);

        assertThat(newYear.getCarriedOverDays()).isEqualByComparingTo(new BigDecimal("5.0"));
        assertThat(newYear.getTotalDays()).isEqualByComparingTo(new BigDecimal("25.0"));
    }

    @Test
    @DisplayName("特別休暇は繰越なし")
    void carryOverSpecial_noCarryOver() {
        Long employeeId = 1L;
        when(leaveBalanceRepository.save(any(LeaveBalance.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveBalance newYear = leaveService.createSpecialLeaveBalance(employeeId, 2026);

        assertThat(newYear.getCarriedOverDays()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(newYear.getTotalDays()).isEqualByComparingTo(new BigDecimal("5.0"));
    }

    @Test
    @DisplayName("代休自動付与 → COMPENSATORY の total_days +1")
    void grantCompensatoryLeave_addsDayToBalance() {
        Long employeeId = 1L;
        LeaveBalance balance = buildBalance(employeeId, LeaveType.COMPENSATORY, new BigDecimal("2.0"), new BigDecimal("0"));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndFiscalYear(employeeId, LeaveType.COMPENSATORY, 2026))
                .thenReturn(Optional.of(balance));
        when(leaveBalanceRepository.save(any(LeaveBalance.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveBalance result = leaveService.grantCompensatoryLeave(employeeId, 2026);

        assertThat(result.getTotalDays()).isEqualByComparingTo(new BigDecimal("3.0"));
    }

    private LeaveBalance buildBalance(Long employeeId, LeaveType type, BigDecimal total, BigDecimal used) {
        return LeaveBalance.builder()
                .id(1L).employeeId(employeeId).leaveType(type)
                .fiscalYear(2026).totalDays(total).usedDays(used)
                .carriedOverDays(BigDecimal.ZERO).version(0L).build();
    }
}

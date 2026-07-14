package com.example.attendance.service;

import com.example.attendance.auth.PasswordPolicyValidator;
import com.example.attendance.controller.dto.CreateEmployeeRequest;
import com.example.attendance.controller.dto.UpdateEmployeeRequest;
import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.model.Employee;
import com.example.attendance.domain.repository.EmployeeRepository;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {

    private EmployeeRepository employeeRepository;
    private EmployeeServiceImpl employeeService;
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        passwordEncoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        employeeService = new EmployeeServiceImpl(employeeRepository, passwordEncoder);
    }

    @Test
    @DisplayName("新規登録: 有効なリクエストで社員が作成され仮パスワードが返される")
    void createEmployee_validInput_createsWithTemporaryPassword() {
        var request = new CreateEmployeeRequest("EMP051", "山田花子", "yamada@example.com", "EMPLOYEE");
        when(employeeRepository.findByEmail("yamada@example.com")).thenReturn(Optional.empty());
        when(employeeRepository.findByEmployeeCode("EMP051")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("encoded-password");
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(51L);
            return e;
        });

        var response = employeeService.createEmployee(request);

        assertThat(response.id()).isEqualTo(51L);
        assertThat(response.name()).isEqualTo("山田花子");
        assertThat(response.email()).isEqualTo("yamada@example.com");
        assertThat(response.role()).isEqualTo("EMPLOYEE");
        assertThat(response.active()).isTrue();
        assertThat(response.temporaryPassword()).isNotBlank();
        assertThat(PasswordPolicyValidator.isValid(response.temporaryPassword())).isTrue();
    }

    @Test
    @DisplayName("新規登録: メール重複時に例外が発生する")
    void createEmployee_duplicateEmail_throwsException() {
        var request = new CreateEmployeeRequest("EMP051", "山田花子", "existing@example.com", "EMPLOYEE");
        when(employeeRepository.findByEmail("existing@example.com"))
                .thenReturn(Optional.of(new Employee()));

        assertThatThrownBy(() -> employeeService.createEmployee(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("編集: 有効なリクエストで社員情報が更新される")
    void updateEmployee_validInput_updatesFields() {
        var existing = Employee.builder()
                .id(1L).name("旧名前").email("old@example.com")
                .role(Role.EMPLOYEE).active(true).version(0L).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.countByRoleAndActiveTrue(Role.ADMIN)).thenReturn(2L);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        var request = new UpdateEmployeeRequest("新名前", "new@example.com", "ADMIN", 0L);
        var response = employeeService.updateEmployee(1L, request);

        assertThat(response.name()).isEqualTo("新名前");
        assertThat(response.email()).isEqualTo("new@example.com");
        assertThat(response.role()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("無効化: 最後の管理者を無効化しようとするとBusinessExceptionが発生する")
    void deactivate_lastAdmin_throwsBusinessException() {
        var admin = Employee.builder()
                .id(1L).role(Role.ADMIN).active(true).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(employeeRepository.countByRoleAndActiveTrue(Role.ADMIN)).thenReturn(1L);

        assertThatThrownBy(() -> employeeService.deactivateEmployee(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("最後の管理者");
    }

    @Test
    @DisplayName("無効化: 一般社員は正常に無効化される")
    void deactivate_normalEmployee_deactivates() {
        var employee = Employee.builder()
                .id(2L).role(Role.EMPLOYEE).active(true).build();
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        employeeService.deactivateEmployee(2L);

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
    }

    @Test
    @DisplayName("パスワードリセット: 仮パスワードがポリシーを満たす")
    void resetPassword_existingEmployee_returnsTemporaryPassword() {
        var employee = Employee.builder().id(1L).active(true).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = employeeService.resetPassword(1L);

        assertThat(response.temporaryPassword()).isNotBlank();
        assertThat(PasswordPolicyValidator.isValid(response.temporaryPassword())).isTrue();
    }

    @Test
    @DisplayName("パスワード変更: 現在のパスワードが不一致だと例外")
    void changePassword_wrongCurrentPassword_throwsException() {
        var employee = Employee.builder()
                .id(1L).password("encoded-old").active(true).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(passwordEncoder.matches("wrong", "encoded-old")).thenReturn(false);

        assertThatThrownBy(() -> employeeService.changePassword(1L, "wrong", "NewPassword456!"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("パスワード変更: ポリシー違反だと例外")
    void changePassword_policyViolation_throwsException() {
        var employee = Employee.builder()
                .id(1L).password("encoded-old").active(true).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(passwordEncoder.matches("correct", "encoded-old")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.changePassword(1L, "correct", "short"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("パスワード");
    }

    @Test
    @DisplayName("パスワード変更: 有効なリクエストでパスワードが更新される")
    void changePassword_valid_updatesPassword() {
        var employee = Employee.builder()
                .id(1L).password("encoded-old").active(true).build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(passwordEncoder.matches("OldPassword123!", "encoded-old")).thenReturn(true);
        when(passwordEncoder.encode("NewPassword456!")).thenReturn("encoded-new");
        when(employeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        employeeService.changePassword(1L, "OldPassword123!", "NewPassword456!");

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("encoded-new");
    }
}

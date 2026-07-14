package com.example.attendance.service.impl;

import com.example.attendance.auth.PasswordPolicyValidator;
import com.example.attendance.controller.dto.*;
import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.model.Employee;
import com.example.attendance.domain.repository.EmployeeRepository;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+";
    private static final String ALL_CHARS = UPPER + LOWER + DIGITS + SYMBOLS;
    private static final int TEMP_PASSWORD_LENGTH = 16;

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.secureRandom = new SecureRandom();
    }

    @Override
    public CreateEmployeeResponse createEmployee(CreateEmployeeRequest request) {
        employeeRepository.findByEmail(request.email()).ifPresent(e -> {
            throw new BusinessException("DUPLICATE_EMAIL", "このメールアドレスは既に使用されています", HttpStatus.CONFLICT);
        });
        employeeRepository.findByEmployeeCode(request.employeeCode()).ifPresent(e -> {
            throw new BusinessException("DUPLICATE_CODE", "この社員コードは既に使用されています", HttpStatus.CONFLICT);
        });

        String temporaryPassword = generateTemporaryPassword();

        Employee employee = Employee.builder()
                .employeeCode(request.employeeCode())
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(temporaryPassword))
                .role(Role.valueOf(request.role()))
                .active(true)
                .build();

        Employee saved = employeeRepository.save(employee);

        return new CreateEmployeeResponse(
                saved.getId(),
                saved.getEmployeeCode(),
                saved.getName(),
                saved.getEmail(),
                saved.getRole().name(),
                saved.isActive(),
                temporaryPassword
        );
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeListResponse searchEmployees(String keyword, String role, Boolean active) {
        Role roleEnum = (role != null && !role.isBlank()) ? Role.valueOf(role) : null;
        String keywordParam = (keyword != null && !keyword.isBlank()) ? keyword : null;
        List<Employee> employees = employeeRepository.search(keywordParam, roleEnum, active);
        List<EmployeeResponse> responses = employees.stream()
                .map(EmployeeResponse::from)
                .toList();
        return new EmployeeListResponse(responses, responses.size());
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Long id) {
        Employee employee = findEmployeeById(id);
        return EmployeeResponse.from(employee);
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, UpdateEmployeeRequest request) {
        Employee employee = findEmployeeById(id);

        Role newRole = Role.valueOf(request.role());
        if (employee.getRole() == Role.ADMIN && newRole == Role.EMPLOYEE) {
            long adminCount = employeeRepository.countByRoleAndActiveTrue(Role.ADMIN);
            if (adminCount <= 1) {
                throw new BusinessException("LAST_ADMIN", "最後の管理者は降格できません", HttpStatus.CONFLICT);
            }
        }

        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setRole(newRole);
        employee.setVersion(request.version());

        Employee saved = employeeRepository.save(employee);
        return EmployeeResponse.from(saved);
    }

    @Override
    public TemporaryPasswordResponse resetPassword(Long id) {
        Employee employee = findEmployeeById(id);
        String temporaryPassword = generateTemporaryPassword();
        employee.setPassword(passwordEncoder.encode(temporaryPassword));
        employeeRepository.save(employee);
        return new TemporaryPasswordResponse(temporaryPassword);
    }

    @Override
    public void deactivateEmployee(Long id) {
        Employee employee = findEmployeeById(id);

        if (employee.getRole() == Role.ADMIN) {
            long adminCount = employeeRepository.countByRoleAndActiveTrue(Role.ADMIN);
            if (adminCount <= 1) {
                throw new BusinessException("LAST_ADMIN", "最後の管理者は無効化できません", HttpStatus.CONFLICT);
            }
        }

        employee.setActive(false);
        employeeRepository.save(employee);
    }

    @Override
    public void changePassword(Long employeeId, String currentPassword, String newPassword) {
        Employee employee = findEmployeeById(employeeId);

        if (!passwordEncoder.matches(currentPassword, employee.getPassword())) {
            throw new BusinessException("WRONG_PASSWORD", "現在のパスワードが正しくありません", HttpStatus.BAD_REQUEST);
        }

        if (!PasswordPolicyValidator.isValid(newPassword)) {
            throw new BusinessException("PASSWORD_POLICY_VIOLATION",
                    "パスワードは12文字以上で、英大文字・英小文字・数字・記号のうち3種類以上を含めてください",
                    HttpStatus.BAD_REQUEST);
        }

        employee.setPassword(passwordEncoder.encode(newPassword));
        employeeRepository.save(employee);
    }

    private Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "社員が見つかりません", HttpStatus.NOT_FOUND));
    }

    private String generateTemporaryPassword() {
        StringBuilder sb = new StringBuilder(TEMP_PASSWORD_LENGTH);
        sb.append(UPPER.charAt(secureRandom.nextInt(UPPER.length())));
        sb.append(LOWER.charAt(secureRandom.nextInt(LOWER.length())));
        sb.append(DIGITS.charAt(secureRandom.nextInt(DIGITS.length())));
        sb.append(SYMBOLS.charAt(secureRandom.nextInt(SYMBOLS.length())));

        for (int i = 4; i < TEMP_PASSWORD_LENGTH; i++) {
            sb.append(ALL_CHARS.charAt(secureRandom.nextInt(ALL_CHARS.length())));
        }

        char[] chars = sb.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = secureRandom.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }
}

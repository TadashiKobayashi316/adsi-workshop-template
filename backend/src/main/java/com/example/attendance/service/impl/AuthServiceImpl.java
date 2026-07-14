package com.example.attendance.service.impl;

import com.example.attendance.auth.JwtUtil;
import com.example.attendance.controller.dto.LoginResponse;
import com.example.attendance.domain.repository.EmployeeRepository;
import com.example.attendance.service.AuthService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(EmployeeRepository employeeRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(String email, String password) {
        var employee = employeeRepository.findByEmail(email)
                .filter(e -> e.isActive())
                .orElseThrow(() -> new BadCredentialsException("メールアドレスまたはパスワードが正しくありません"));

        if (!passwordEncoder.matches(password, employee.getPassword())) {
            throw new BadCredentialsException("メールアドレスまたはパスワードが正しくありません");
        }

        String token = jwtUtil.generateToken(
                employee.getId(), employee.getEmail(), employee.getRole().name());

        var employeeDto = new LoginResponse.EmployeeDto(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getName(),
                employee.getEmail(),
                employee.getRole().name()
        );

        return new LoginResponse(token, employeeDto);
    }
}

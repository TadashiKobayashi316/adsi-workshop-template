package com.example.attendance.controller;

import com.example.attendance.controller.dto.ChangePasswordRequest;
import com.example.attendance.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final EmployeeService employeeService;

    public ProfileController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(
            Principal principal,
            @Valid @RequestBody ChangePasswordRequest request) {
        Long employeeId = Long.valueOf(principal.getName());
        employeeService.changePassword(employeeId, request.currentPassword(), request.newPassword());
        return ResponseEntity.ok(Map.of("message", "パスワードを変更しました"));
    }
}

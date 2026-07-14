package com.example.attendance.service;

import com.example.attendance.controller.dto.CreateEmployeeRequest;
import com.example.attendance.controller.dto.CreateEmployeeResponse;
import com.example.attendance.controller.dto.EmployeeListResponse;
import com.example.attendance.controller.dto.EmployeeResponse;
import com.example.attendance.controller.dto.TemporaryPasswordResponse;
import com.example.attendance.controller.dto.UpdateEmployeeRequest;

public interface EmployeeService {

    CreateEmployeeResponse createEmployee(CreateEmployeeRequest request);

    EmployeeListResponse searchEmployees(String keyword, String role, Boolean active);

    EmployeeResponse getEmployee(Long id);

    EmployeeResponse updateEmployee(Long id, UpdateEmployeeRequest request);

    TemporaryPasswordResponse resetPassword(Long id);

    void deactivateEmployee(Long id);

    void changePassword(Long employeeId, String currentPassword, String newPassword);
}

package com.example.attendance.controller;

import com.example.attendance.auth.JwtUtil;
import com.example.attendance.auth.SecurityConfig;
import com.example.attendance.controller.dto.*;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminEmployeeController.class)
@Import(SecurityConfig.class)
class AdminEmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("社員新規登録: 管理者は201が返る")
    @WithMockUser(roles = "ADMIN")
    void createEmployee_asAdmin_returns201() throws Exception {
        var request = new CreateEmployeeRequest("EMP051", "山田花子", "yamada@example.com", "EMPLOYEE");
        var response = new CreateEmployeeResponse(51L, "EMP051", "山田花子", "yamada@example.com", "EMPLOYEE", true, "TempPass123!");
        when(employeeService.createEmployee(any())).thenReturn(response);

        mockMvc.perform(post("/api/admin/employees")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(51))
                .andExpect(jsonPath("$.temporaryPassword").value("TempPass123!"));
    }

    @Test
    @DisplayName("社員新規登録: 一般社員は403が返る")
    @WithMockUser(roles = "EMPLOYEE")
    void createEmployee_asEmployee_returns403() throws Exception {
        var request = new CreateEmployeeRequest("EMP051", "山田花子", "yamada@example.com", "EMPLOYEE");

        mockMvc.perform(post("/api/admin/employees")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("社員一覧: キーワードでフィルタできる")
    @WithMockUser(roles = "ADMIN")
    void getEmployees_withKeyword_filtersResults() throws Exception {
        var employees = List.of(
                new EmployeeResponse(1L, "EMP001", "田中太郎", "tanaka@example.com", "ADMIN", true, 0L)
        );
        when(employeeService.searchEmployees("田中", null, null))
                .thenReturn(new EmployeeListResponse(employees, 1));

        mockMvc.perform(get("/api/admin/employees").param("keyword", "田中"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.employees[0].name").value("田中太郎"));
    }

    @Test
    @DisplayName("社員無効化: 最後の管理者は409が返る")
    @WithMockUser(roles = "ADMIN")
    void deactivateEmployee_lastAdmin_returns409() throws Exception {
        doThrow(new BusinessException("LAST_ADMIN", "最後の管理者は無効化できません", HttpStatus.CONFLICT))
                .when(employeeService).deactivateEmployee(1L);

        mockMvc.perform(put("/api/admin/employees/1/deactivate")
                        .with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("LAST_ADMIN"));
    }

    @Test
    @DisplayName("パスワードリセット: 管理者は200が返る")
    @WithMockUser(roles = "ADMIN")
    void resetPassword_asAdmin_returns200() throws Exception {
        when(employeeService.resetPassword(1L))
                .thenReturn(new TemporaryPasswordResponse("NewTemp123!@"));

        mockMvc.perform(put("/api/admin/employees/1/reset-password")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temporaryPassword").value("NewTemp123!@"));
    }
}

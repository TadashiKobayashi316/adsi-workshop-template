package com.example.attendance.controller;

import com.example.attendance.auth.JwtUtil;
import com.example.attendance.controller.dto.ChangePasswordRequest;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("パスワード変更: 有効なリクエストで200が返る")
    @WithMockUser(username = "1")
    void changePassword_validRequest_returns200() throws Exception {
        var request = new ChangePasswordRequest("OldPassword123!", "NewPassword456!");
        doNothing().when(employeeService).changePassword(1L, "OldPassword123!", "NewPassword456!");

        mockMvc.perform(put("/api/profile/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .principal(() -> "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("パスワードを変更しました"));
    }

    @Test
    @DisplayName("パスワード変更: 現在のパスワード不一致で400が返る")
    @WithMockUser(username = "1")
    void changePassword_wrongCurrent_returns400() throws Exception {
        var request = new ChangePasswordRequest("wrong", "NewPassword456!");
        doThrow(new BusinessException("WRONG_PASSWORD", "現在のパスワードが正しくありません", HttpStatus.BAD_REQUEST))
                .when(employeeService).changePassword(1L, "wrong", "NewPassword456!");

        mockMvc.perform(put("/api/profile/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .principal(() -> "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("WRONG_PASSWORD"));
    }

    @Test
    @DisplayName("パスワード変更: ポリシー違反で400が返る")
    @WithMockUser(username = "1")
    void changePassword_policyViolation_returns400() throws Exception {
        var request = new ChangePasswordRequest("OldPassword123!", "short");
        doThrow(new BusinessException("PASSWORD_POLICY_VIOLATION",
                "パスワードは12文字以上で、英大文字・英小文字・数字・記号のうち3種類以上を含めてください",
                HttpStatus.BAD_REQUEST))
                .when(employeeService).changePassword(1L, "OldPassword123!", "short");

        mockMvc.perform(put("/api/profile/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .principal(() -> "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("PASSWORD_POLICY_VIOLATION"));
    }
}

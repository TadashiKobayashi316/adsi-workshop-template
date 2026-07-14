package com.example.attendance.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank(message = "現在のパスワードは必須です")
        String currentPassword,

        @NotBlank(message = "新しいパスワードは必須です")
        String newPassword
) {
}

package com.example.attendance.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateEmployeeRequest(
        @NotBlank(message = "氏名は必須です")
        @Size(max = 100, message = "氏名は100文字以内です")
        String name,

        @NotBlank(message = "メールアドレスは必須です")
        @Email(message = "メールアドレスの形式が正しくありません")
        @Size(max = 255, message = "メールアドレスは255文字以内です")
        String email,

        @NotBlank(message = "ロールは必須です")
        @Pattern(regexp = "ADMIN|EMPLOYEE", message = "ロールはADMINまたはEMPLOYEEを指定してください")
        String role,

        @NotNull(message = "バージョンは必須です")
        Long version
) {
}

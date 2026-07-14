package com.example.attendance.service;

import com.example.attendance.controller.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(String email, String password);
}

package com.example.attendance.service;

import com.example.attendance.controller.dto.WorkingTimeResponse;

import java.time.LocalDate;

public interface WorkingTimeService {

    WorkingTimeResponse calculateDaily(Long employeeId, LocalDate date);
}

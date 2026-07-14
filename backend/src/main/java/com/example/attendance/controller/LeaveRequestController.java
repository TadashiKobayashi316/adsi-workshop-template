package com.example.attendance.controller;

import com.example.attendance.controller.dto.LeaveBalanceResponse;
import com.example.attendance.controller.dto.LeaveRequestCreateRequest;
import com.example.attendance.controller.dto.LeaveRequestResponse;
import com.example.attendance.domain.model.LeaveBalance;
import com.example.attendance.domain.model.LeaveRequest;
import com.example.attendance.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LeaveRequestController {

    private final LeaveService leaveService;

    public LeaveRequestController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping("/leave-requests")
    public ResponseEntity<LeaveRequestResponse> create(
            Authentication auth,
            @Valid @RequestBody LeaveRequestCreateRequest request) {
        LeaveRequest result = leaveService.requestLeave(
                employeeId(auth), request.leaveType(), request.leaveDate(), request.reason());
        return ResponseEntity.status(HttpStatus.CREATED).body(LeaveRequestResponse.from(result));
    }

    @GetMapping("/leave-requests")
    public ResponseEntity<List<LeaveRequestResponse>> list(
            Authentication auth,
            @RequestParam int year,
            @RequestParam int month) {
        List<LeaveRequest> requests = leaveService.getMyRequests(employeeId(auth), year, month);
        List<LeaveRequestResponse> responses = requests.stream()
                .map(LeaveRequestResponse::from).toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/leave-balances")
    public ResponseEntity<Map<String, Object>> balances(
            Authentication auth,
            @RequestParam int fiscalYear) {
        List<LeaveBalance> balances = leaveService.getBalances(employeeId(auth), fiscalYear);
        List<LeaveBalanceResponse> responses = balances.stream()
                .map(LeaveBalanceResponse::from).toList();
        return ResponseEntity.ok(Map.of("fiscalYear", fiscalYear, "balances", responses));
    }

    private Long employeeId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }
}

package com.example.attendance.controller;

import com.example.attendance.controller.dto.LeaveRequestResponse;
import com.example.attendance.controller.dto.RejectRequest;
import com.example.attendance.domain.model.LeaveRequest;
import com.example.attendance.service.LeaveService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/leave-requests")
public class AdminLeaveController {

    private final LeaveService leaveService;

    public AdminLeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @GetMapping
    public ResponseEntity<List<LeaveRequestResponse>> pending(@RequestParam(defaultValue = "PENDING") String status) {
        List<LeaveRequest> requests = leaveService.getPendingRequests();
        List<LeaveRequestResponse> responses = requests.stream()
                .map(LeaveRequestResponse::from).toList();
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<LeaveRequestResponse> approve(
            @PathVariable Long id, Authentication auth) {
        LeaveRequest result = leaveService.approveLeave(id, employeeId(auth));
        return ResponseEntity.ok(LeaveRequestResponse.from(result));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<LeaveRequestResponse> reject(
            @PathVariable Long id,
            Authentication auth,
            @RequestBody(required = false) RejectRequest request) {
        String reason = request != null ? request.reason() : null;
        LeaveRequest result = leaveService.rejectLeave(id, employeeId(auth), reason);
        return ResponseEntity.ok(LeaveRequestResponse.from(result));
    }

    private Long employeeId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }
}

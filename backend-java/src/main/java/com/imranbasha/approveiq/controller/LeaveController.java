package com.imranbasha.approveiq.controller;

import com.imranbasha.approveiq.dto.Dtos.ApplyLeaveRequest;
import com.imranbasha.approveiq.dto.Dtos.DashboardStats;
import com.imranbasha.approveiq.dto.Dtos.DecisionRequest;
import com.imranbasha.approveiq.dto.Dtos.LeaveResponse;
import com.imranbasha.approveiq.model.Role;
import com.imranbasha.approveiq.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping("/leaves")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveResponse applyLeave(@Valid @RequestBody ApplyLeaveRequest request) {
        return leaveService.applyLeave(request);
    }

    /** Employee polls this endpoint to track status (no websockets). */
    @GetMapping("/leaves/my")
    public List<LeaveResponse> myLeaves(@RequestParam String employeeId) {
        return leaveService.myLeaves(employeeId);
    }

    @GetMapping("/leaves/{id}")
    public LeaveResponse getLeave(@PathVariable String id) {
        return leaveService.getLeave(id);
    }

    /** Approval queue: ?role=MANAGER or ?role=HR */
    @GetMapping("/leaves/pending")
    public List<LeaveResponse> pending(@RequestParam Role role) {
        return leaveService.pendingForRole(role);
    }

    @PostMapping("/leaves/{id}/approve")
    public LeaveResponse approve(@PathVariable String id, @Valid @RequestBody DecisionRequest request) {
        return leaveService.approve(id, request);
    }

    @PostMapping("/leaves/{id}/reject")
    public LeaveResponse reject(@PathVariable String id, @Valid @RequestBody DecisionRequest request) {
        return leaveService.reject(id, request);
    }

    @GetMapping("/dashboard/stats")
    public DashboardStats dashboardStats() {
        return leaveService.dashboardStats();
    }
}

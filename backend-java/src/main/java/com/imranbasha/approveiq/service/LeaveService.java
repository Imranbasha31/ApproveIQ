package com.imranbasha.approveiq.service;

import com.imranbasha.approveiq.dto.Dtos.ApplyLeaveRequest;
import com.imranbasha.approveiq.dto.Dtos.DashboardStats;
import com.imranbasha.approveiq.dto.Dtos.DecisionRequest;
import com.imranbasha.approveiq.dto.Dtos.LeaveResponse;
import com.imranbasha.approveiq.exception.ApiException;
import com.imranbasha.approveiq.model.ApprovalStage;
import com.imranbasha.approveiq.model.LeaveRequest;
import com.imranbasha.approveiq.model.LeaveStatus;
import com.imranbasha.approveiq.model.Role;
import com.imranbasha.approveiq.model.User;
import com.imranbasha.approveiq.repository.LeaveRepository;
import com.imranbasha.approveiq.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public LeaveService(LeaveRepository leaveRepository,
                        UserRepository userRepository,
                        UserService userService) {
        this.leaveRepository = leaveRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    public LeaveResponse applyLeave(ApplyLeaveRequest request) {
        User employee = userService.requireUser(request.employeeId());
        if (request.endDate().isBefore(request.startDate())) {
            throw ApiException.badRequest("End date cannot be before start date.");
        }
        LeaveRequest leave = new LeaveRequest(employee.getId(), employee.getName(),
                request.leaveType(), request.startDate(), request.endDate(), request.reason());
        return LeaveResponse.from(leaveRepository.save(leave));
    }

    public List<LeaveResponse> myLeaves(String employeeId) {
        userService.requireUser(employeeId);
        return leaveRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId)
                .stream().map(LeaveResponse::from).toList();
    }

    /** Pending queue for a role: Managers see stage MANAGER, HR sees stage HR. */
    public List<LeaveResponse> pendingForRole(Role role) {
        ApprovalStage stage = switch (role) {
            case MANAGER -> ApprovalStage.MANAGER;
            case HR -> ApprovalStage.HR;
            case EMPLOYEE -> throw ApiException.forbidden("Employees do not have an approval queue.");
        };
        return leaveRepository.findByStatusAndCurrentStage(LeaveStatus.PENDING, stage)
                .stream().map(LeaveResponse::from).toList();
    }

    public LeaveResponse approve(String leaveId, DecisionRequest request) {
        LeaveRequest leave = requireLeave(leaveId);
        User approver = userService.requireUser(request.approverId());
        ApprovalPolicy.approve(leave, approver, request.comment());
        return LeaveResponse.from(leaveRepository.save(leave));
    }

    public LeaveResponse reject(String leaveId, DecisionRequest request) {
        LeaveRequest leave = requireLeave(leaveId);
        User approver = userService.requireUser(request.approverId());
        ApprovalPolicy.reject(leave, approver, request.comment());
        return LeaveResponse.from(leaveRepository.save(leave));
    }

    public LeaveResponse getLeave(String leaveId) {
        return LeaveResponse.from(requireLeave(leaveId));
    }

    public DashboardStats dashboardStats() {
        return new DashboardStats(
                userRepository.count(),
                leaveRepository.count(),
                leaveRepository.countByStatus(LeaveStatus.PENDING),
                leaveRepository.countByStatus(LeaveStatus.APPROVED),
                leaveRepository.countByStatus(LeaveStatus.REJECTED),
                leaveRepository.findByStatusAndCurrentStage(LeaveStatus.PENDING, ApprovalStage.MANAGER).size(),
                leaveRepository.findByStatusAndCurrentStage(LeaveStatus.PENDING, ApprovalStage.HR).size());
    }

    private LeaveRequest requireLeave(String leaveId) {
        return leaveRepository.findById(leaveId)
                .orElseThrow(() -> ApiException.notFound("Leave request not found: " + leaveId));
    }
}

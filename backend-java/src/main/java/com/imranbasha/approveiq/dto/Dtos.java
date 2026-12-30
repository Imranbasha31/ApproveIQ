package com.imranbasha.approveiq.dto;

import com.imranbasha.approveiq.model.ApprovalStage;
import com.imranbasha.approveiq.model.LeaveRequest;
import com.imranbasha.approveiq.model.LeaveStatus;
import com.imranbasha.approveiq.model.Role;
import com.imranbasha.approveiq.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Request and response DTOs kept in one file for easy reading. */
public final class Dtos {

    private Dtos() {
    }

    public record CreateUserRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            String department,
            @NotNull Role role) {
    }

    public record UserResponse(String id, String name, String email, String department, Role role) {
        public static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                    user.getDepartment(), user.getRole());
        }
    }

    public record ApplyLeaveRequest(
            @NotBlank String employeeId,
            @NotBlank String leaveType,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotBlank String reason) {
    }

    public record DecisionRequest(
            @NotBlank String approverId,
            String comment) {
    }

    public record LeaveResponse(
            String id,
            String employeeId,
            String employeeName,
            String leaveType,
            LocalDate startDate,
            LocalDate endDate,
            String reason,
            LeaveStatus status,
            ApprovalStage currentStage,
            String managerDecisionBy,
            String hrDecisionBy,
            String decisionComment,
            List<String> history,
            Instant createdAt,
            Instant updatedAt) {

        public static LeaveResponse from(LeaveRequest leave) {
            return new LeaveResponse(leave.getId(), leave.getEmployeeId(), leave.getEmployeeName(),
                    leave.getLeaveType(), leave.getStartDate(), leave.getEndDate(), leave.getReason(),
                    leave.getStatus(), leave.getCurrentStage(), leave.getManagerDecisionBy(),
                    leave.getHrDecisionBy(), leave.getDecisionComment(), leave.getHistory(),
                    leave.getCreatedAt(), leave.getUpdatedAt());
        }
    }

    public record DashboardStats(long totalUsers, long totalLeaves, long pending,
                                 long approved, long rejected,
                                 long waitingForManager, long waitingForHr) {
    }
}

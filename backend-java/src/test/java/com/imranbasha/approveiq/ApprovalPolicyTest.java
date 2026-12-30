package com.imranbasha.approveiq;

import com.imranbasha.approveiq.exception.ApiException;
import com.imranbasha.approveiq.model.ApprovalStage;
import com.imranbasha.approveiq.model.LeaveRequest;
import com.imranbasha.approveiq.model.LeaveStatus;
import com.imranbasha.approveiq.model.Role;
import com.imranbasha.approveiq.model.User;
import com.imranbasha.approveiq.service.ApprovalPolicy;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApprovalPolicyTest {

    private final User employee = new User("Imran", "imran@example.com", "IT", Role.EMPLOYEE);
    private final User manager = new User("Priya", "priya@example.com", "IT", Role.MANAGER);
    private final User hr = new User("Arun", "arun@example.com", "HR", Role.HR);

    private LeaveRequest newLeave() {
        return new LeaveRequest("emp1", "Imran", "SICK",
                LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 6), "Fever");
    }

    @Test
    void managerApproveThenHrApproveBecomesApproved() {
        LeaveRequest leave = newLeave();

        ApprovalPolicy.approve(leave, manager, "Ok");
        assertEquals(LeaveStatus.PENDING, leave.getStatus());
        assertEquals(ApprovalStage.HR, leave.getCurrentStage());
        assertEquals("Priya", leave.getManagerDecisionBy());

        ApprovalPolicy.approve(leave, hr, "Approved");
        assertEquals(LeaveStatus.APPROVED, leave.getStatus());
        assertEquals(ApprovalStage.DONE, leave.getCurrentStage());
        assertEquals("Arun", leave.getHrDecisionBy());
    }

    @Test
    void managerRejectEndsRequest() {
        LeaveRequest leave = newLeave();
        ApprovalPolicy.reject(leave, manager, "Team deadline");
        assertEquals(LeaveStatus.REJECTED, leave.getStatus());
        assertEquals(ApprovalStage.DONE, leave.getCurrentStage());
    }

    @Test
    void hrRejectAfterManagerApproveEndsRequest() {
        LeaveRequest leave = newLeave();
        ApprovalPolicy.approve(leave, manager, null);
        ApprovalPolicy.reject(leave, hr, "No leave balance");
        assertEquals(LeaveStatus.REJECTED, leave.getStatus());
        assertEquals("Arun", leave.getHrDecisionBy());
    }

    @Test
    void employeeCannotApprove() {
        LeaveRequest leave = newLeave();
        assertThrows(ApiException.class, () -> ApprovalPolicy.approve(leave, employee, null));
        assertEquals(LeaveStatus.PENDING, leave.getStatus());
    }

    @Test
    void hrCannotSkipManagerStage() {
        LeaveRequest leave = newLeave();
        assertThrows(ApiException.class, () -> ApprovalPolicy.approve(leave, hr, null));
        assertEquals(ApprovalStage.MANAGER, leave.getCurrentStage());
    }

    @Test
    void decidedRequestCannotBeDecidedAgain() {
        LeaveRequest leave = newLeave();
        ApprovalPolicy.reject(leave, manager, "No");
        assertThrows(ApiException.class, () -> ApprovalPolicy.approve(leave, manager, null));
    }
}

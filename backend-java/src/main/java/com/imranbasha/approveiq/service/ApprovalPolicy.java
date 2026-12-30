package com.imranbasha.approveiq.service;

import com.imranbasha.approveiq.exception.ApiException;
import com.imranbasha.approveiq.model.ApprovalStage;
import com.imranbasha.approveiq.model.LeaveRequest;
import com.imranbasha.approveiq.model.LeaveStatus;
import com.imranbasha.approveiq.model.Role;
import com.imranbasha.approveiq.model.User;

/**
 * Pure approval-flow rules, kept separate from the database so they are easy to unit test.
 *
 * Flow: Employee applies -> MANAGER approves -> HR approves -> APPROVED.
 * A rejection at any stage ends the request as REJECTED.
 */
public final class ApprovalPolicy {

    private ApprovalPolicy() {
    }

    public static void approve(LeaveRequest leave, User approver, String comment) {
        requirePending(leave);
        if (leave.getCurrentStage() == ApprovalStage.MANAGER) {
            requireRole(approver, Role.MANAGER, "Only a Manager can approve at the Manager stage.");
            leave.setManagerDecisionBy(approver.getName());
            leave.setCurrentStage(ApprovalStage.HR);
            leave.getHistory().add("MANAGER approved by " + approver.getName() + note(comment));
        } else if (leave.getCurrentStage() == ApprovalStage.HR) {
            requireRole(approver, Role.HR, "Only HR can give final approval.");
            leave.setHrDecisionBy(approver.getName());
            leave.setStatus(LeaveStatus.APPROVED);
            leave.setCurrentStage(ApprovalStage.DONE);
            leave.getHistory().add("HR approved by " + approver.getName() + note(comment));
        }
        leave.setDecisionComment(comment);
        leave.touch();
    }

    public static void reject(LeaveRequest leave, User approver, String comment) {
        requirePending(leave);
        if (leave.getCurrentStage() == ApprovalStage.MANAGER) {
            requireRole(approver, Role.MANAGER, "Only a Manager can reject at the Manager stage.");
            leave.setManagerDecisionBy(approver.getName());
            leave.getHistory().add("MANAGER rejected by " + approver.getName() + note(comment));
        } else if (leave.getCurrentStage() == ApprovalStage.HR) {
            requireRole(approver, Role.HR, "Only HR can reject at the HR stage.");
            leave.setHrDecisionBy(approver.getName());
            leave.getHistory().add("HR rejected by " + approver.getName() + note(comment));
        }
        leave.setStatus(LeaveStatus.REJECTED);
        leave.setCurrentStage(ApprovalStage.DONE);
        leave.setDecisionComment(comment);
        leave.touch();
    }

    private static void requirePending(LeaveRequest leave) {
        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw ApiException.conflict("Leave request is already " + leave.getStatus() + ".");
        }
    }

    private static void requireRole(User user, Role expected, String message) {
        if (user.getRole() != expected) {
            throw ApiException.forbidden(message);
        }
    }

    private static String note(String comment) {
        return (comment == null || comment.isBlank()) ? "" : ": " + comment;
    }
}

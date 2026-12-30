package com.imranbasha.approveiq.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "leave_requests")
public class LeaveRequest {

    @Id
    private String id;

    private String employeeId;
    private String employeeName;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;

    private LeaveStatus status = LeaveStatus.PENDING;
    private ApprovalStage currentStage = ApprovalStage.MANAGER;

    private String managerDecisionBy;
    private String hrDecisionBy;
    private String decisionComment;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    /** Simple audit trail, e.g. "MANAGER approved by Priya", "HR rejected by Arun: ...". */
    private List<String> history = new ArrayList<>();

    public LeaveRequest() {
    }

    public LeaveRequest(String employeeId, String employeeName, String leaveType,
                        LocalDate startDate, LocalDate endDate, String reason) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.history.add("Applied by " + employeeName);
    }

    public void touch() {
        this.updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getLeaveType() { return leaveType; }
    public void setLeaveType(String leaveType) { this.leaveType = leaveType; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LeaveStatus getStatus() { return status; }
    public void setStatus(LeaveStatus status) { this.status = status; }
    public ApprovalStage getCurrentStage() { return currentStage; }
    public void setCurrentStage(ApprovalStage currentStage) { this.currentStage = currentStage; }
    public String getManagerDecisionBy() { return managerDecisionBy; }
    public void setManagerDecisionBy(String managerDecisionBy) { this.managerDecisionBy = managerDecisionBy; }
    public String getHrDecisionBy() { return hrDecisionBy; }
    public void setHrDecisionBy(String hrDecisionBy) { this.hrDecisionBy = hrDecisionBy; }
    public String getDecisionComment() { return decisionComment; }
    public void setDecisionComment(String decisionComment) { this.decisionComment = decisionComment; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public List<String> getHistory() { return history; }
    public void setHistory(List<String> history) { this.history = history; }
}

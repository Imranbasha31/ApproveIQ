package com.imranbasha.approveiq.repository;

import com.imranbasha.approveiq.model.ApprovalStage;
import com.imranbasha.approveiq.model.LeaveRequest;
import com.imranbasha.approveiq.model.LeaveStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LeaveRepository extends MongoRepository<LeaveRequest, String> {
    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(String employeeId);
    List<LeaveRequest> findByStatusAndCurrentStage(LeaveStatus status, ApprovalStage currentStage);
    long countByStatus(LeaveStatus status);
}

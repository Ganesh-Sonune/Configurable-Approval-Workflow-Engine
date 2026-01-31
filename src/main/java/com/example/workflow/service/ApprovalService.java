package com.example.workflow.service;

import com.example.workflow.domain.entity.ApprovalHistory;
import com.example.workflow.domain.entity.ApprovalStep;
import com.example.workflow.domain.entity.Request;
import com.example.workflow.domain.enums.ApprovalAction;
import com.example.workflow.domain.enums.RequestStatus;
import com.example.workflow.exception.InvalidWorkflowStateException;
import com.example.workflow.exception.UnauthorizedWorkflowActionException;
import com.example.workflow.exception.WorkflowNotFoundException;
import com.example.workflow.repository.ApprovalHistoryRepository;
import com.example.workflow.repository.ApprovalStepRepository;
import com.example.workflow.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final RequestRepository requestRepository;
    private final ApprovalStepRepository approvalStepRepository;
    private final ApprovalHistoryRepository historyRepository;

    // ---------------- APPROVE ----------------
    @Transactional
    public RequestStatus approve(Long requestId, String username, boolean isAdmin) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new WorkflowNotFoundException("Request not found")
                );

        if (request.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new InvalidWorkflowStateException(
                    "Request is not in approvable state"
            );
        }

        if (!isAdmin && request.getCreatedBy().equals(username)) {
            throw new UnauthorizedWorkflowActionException(
                    "Requester cannot approve own request"
            );
        }

        List<ApprovalStep> steps =
                approvalStepRepository.findByRequestTypeOrderByStepOrderAsc(request.getType());

        ApprovalStep currentStep = steps.stream()
                .filter(s -> s.getStepOrder().equals(request.getCurrentStep()))
                .findFirst()
                .orElseThrow(() ->
                        new InvalidWorkflowStateException("Invalid workflow state")
                );

        // Role validation ONLY for non-admin
        if (!isAdmin && !"APPROVER".equals(currentStep.getRole())) {
            throw new UnauthorizedWorkflowActionException(
                    "User role cannot approve this step"
            );
        }

        // Save history
        historyRepository.save(
                ApprovalHistory.builder()
                        .request(request)
                        .action(ApprovalAction.APPROVE)
                        .actionBy(username)
                        .actionAt(LocalDateTime.now())
                        .build()
        );

        // 🔥 ADMIN OVERRIDE
        if (isAdmin) {
            request.setStatus(RequestStatus.APPROVED);
        } else {
            int nextIndex = steps.indexOf(currentStep) + 1;
            if (nextIndex < steps.size()) {
                request.setCurrentStep(steps.get(nextIndex).getStepOrder());
            } else {
                request.setStatus(RequestStatus.APPROVED);
            }
        }

        requestRepository.save(request);
        return request.getStatus();

    }

    // ---------------- REJECT ----------------
    @Transactional
    public RequestStatus reject(Long requestId, String username, boolean isAdmin) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new WorkflowNotFoundException("Request not found")
                );

        if (request.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new InvalidWorkflowStateException(
                    "Request is not in rejectable state"
            );
        }

        if (!isAdmin && request.getCreatedBy().equals(username)) {
            throw new UnauthorizedWorkflowActionException(
                    "Requester cannot reject own request"
            );
        }

        historyRepository.save(
                ApprovalHistory.builder()
                        .request(request)
                        .action(ApprovalAction.REJECT)
                        .actionBy(username)
                        .actionAt(LocalDateTime.now())
                        .build()
        );

        requestRepository.save(request);
        return request.getStatus();

    }
}

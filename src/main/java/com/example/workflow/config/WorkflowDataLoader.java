package com.example.workflow.config;

import com.example.workflow.domain.entity.ApprovalStep;
import com.example.workflow.domain.enums.RequestType;
import com.example.workflow.repository.ApprovalStepRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkflowDataLoader {

    private final ApprovalStepRepository approvalStepRepository;

    @PostConstruct
    public void loadWorkflows() {

        if (!approvalStepRepository.findAll().isEmpty()) {
            return;
        }

        // LEAVE workflow
        approvalStepRepository.save(
                ApprovalStep.builder()
                        .requestType(RequestType.LEAVE)
                        .stepOrder(1)
                        .role("APPROVER")
                        .build()
        );

        approvalStepRepository.save(
                ApprovalStep.builder()
                        .requestType(RequestType.LEAVE)
                        .stepOrder(2)
                        .role("ADMIN")
                        .build()
        );

        // EXPENSE workflow
        approvalStepRepository.save(
                ApprovalStep.builder()
                        .requestType(RequestType.EXPENSE)
                        .stepOrder(1)
                        .role("APPROVER")
                        .build()
        );

        approvalStepRepository.save(
                ApprovalStep.builder()
                        .requestType(RequestType.EXPENSE)
                        .stepOrder(2)
                        .role("APPROVER")
                        .build()
        );

        approvalStepRepository.save(
                ApprovalStep.builder()
                        .requestType(RequestType.EXPENSE)
                        .stepOrder(3)
                        .role("ADMIN")
                        .build()
        );
    }
}

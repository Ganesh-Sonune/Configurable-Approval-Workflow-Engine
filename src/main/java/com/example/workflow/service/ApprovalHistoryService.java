package com.example.workflow.service;

import com.example.workflow.domain.entity.Request;
import com.example.workflow.dto.ApprovalHistoryResponseDto;
import com.example.workflow.exception.UnauthorizedWorkflowActionException;
import com.example.workflow.exception.WorkflowNotFoundException;
import com.example.workflow.repository.ApprovalHistoryRepository;
import com.example.workflow.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalHistoryService {

    private final ApprovalHistoryRepository historyRepository;
    private final RequestRepository requestRepository;

    public List<ApprovalHistoryResponseDto> getHistory(
            Long requestId,
            String username,
            boolean isAdmin
    ) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new WorkflowNotFoundException("Request not found")
                );

        // REQUESTER can see only their own request
        if (!isAdmin && !request.getCreatedBy().equals(username)) {
            throw new UnauthorizedWorkflowActionException(
                    "You are not allowed to view this request history"
            );
        }

        return historyRepository
                .findByRequestIdOrderByActionAtAsc(requestId)
                .stream()
                .map(h -> ApprovalHistoryResponseDto.builder()
                        .action(h.getAction())
                        .actionBy(h.getActionBy())
                        .actionAt(h.getActionAt())
                        .build()
                )
                .toList();
    }
}

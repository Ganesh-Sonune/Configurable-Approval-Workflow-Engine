package com.example.workflow.service;

import com.example.workflow.domain.entity.Request;
import com.example.workflow.domain.enums.RequestStatus;
import com.example.workflow.dto.RequestCreateDto;
import com.example.workflow.dto.RequestResponseDto;
import com.example.workflow.repository.ApprovalStepRepository;
import com.example.workflow.repository.RequestRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final RequestRepository requestRepository;
    private final ApprovalStepRepository approvalStepRepository;

    @Transactional
    public Request create(RequestCreateDto dto, String username) {

        // Validate workflow exists
        var steps = approvalStepRepository
                .findByRequestTypeOrderByStepOrderAsc(dto.getType());

        if (steps.isEmpty()) {
            throw new IllegalStateException("No workflow configured for request type");
        }

        Request request = Request.builder()
                .type(dto.getType())
                .status(RequestStatus.IN_PROGRESS)
                .createdBy(username)
                .createdAt(LocalDateTime.now())
                .currentStep(steps.get(0).getStepOrder())
                .build();

        return requestRepository.save(request);
    }

    public RequestResponseDto getById(Long id) {

        Request request = requestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Request not found"));

        String role = approvalStepRepository
                .findByRequestTypeOrderByStepOrderAsc(request.getType())
                .stream()
                .filter(step -> step.getStepOrder().equals(request.getCurrentStep()))
                .findFirst()
                .map(step -> step.getRole())
                .orElse(null);

        return RequestResponseDto.builder()
                .id(request.getId())
                .type(request.getType())
                .status(request.getStatus())
                .createdBy(request.getCreatedBy())
                .createdAt(request.getCreatedAt())
                .currentStep(request.getCurrentStep())
                .currentApproverRole(role)
                .build();
    }
}

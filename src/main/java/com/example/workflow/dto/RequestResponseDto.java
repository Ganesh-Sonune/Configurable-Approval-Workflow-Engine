package com.example.workflow.dto;

import com.example.workflow.domain.enums.RequestStatus;
import com.example.workflow.domain.enums.RequestType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class RequestResponseDto {

    private Long id;
    private RequestType type;
    private RequestStatus status;
    private String createdBy;
    private LocalDateTime createdAt;
    private Integer currentStep;
    private String currentApproverRole;
}

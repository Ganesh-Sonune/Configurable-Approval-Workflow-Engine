package com.example.workflow.dto;

import com.example.workflow.domain.enums.ApprovalAction;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ApprovalHistoryResponseDto {

    private ApprovalAction action;
    private String actionBy;
    private LocalDateTime actionAt;
}

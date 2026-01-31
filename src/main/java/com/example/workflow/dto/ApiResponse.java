package com.example.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiResponse {

    private String status;   // APPROVED / REJECTED
    private String message;
}

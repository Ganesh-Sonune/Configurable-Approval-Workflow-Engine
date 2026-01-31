package com.example.workflow.controller;

import com.example.workflow.dto.ApiResponse;
import com.example.workflow.dto.RequestCreateDto;
import com.example.workflow.dto.RequestResponseDto;
import com.example.workflow.service.ApprovalHistoryService;
import com.example.workflow.service.ApprovalService;
import com.example.workflow.service.RequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
public class RequestController {

    private final RequestService requestService;
    private final ApprovalService approvalService;
    private final ApprovalHistoryService approvalHistoryService;


    @GetMapping("/history/{id}")
    public Object getHistory(@PathVariable Long id) {

        var auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        return approvalHistoryService.getHistory(id, username, isAdmin);
    }

    // ---------------- CREATE REQUEST ----------------
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object create(@Valid @RequestBody RequestCreateDto dto) {

        var auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        return requestService.create(dto, username);
    }

    // ---------------- GET REQUEST ----------------
    @GetMapping("/{id}")
    public RequestResponseDto getById(@PathVariable Long id) {
        return requestService.getById(id);
    }

    // ---------------- APPROVE ----------------
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse> approve(@PathVariable Long id) {

        var auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        var status = approvalService.approve(id, username, isAdmin);

        return ResponseEntity.ok(
                new ApiResponse(
                        status.name(),
                        "Request approved successfully"
                )
        );
    }


    // ---------------- REJECT ----------------
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse> reject(@PathVariable Long id) {

        var auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        var status = approvalService.reject(id, username, isAdmin);

        return ResponseEntity.ok(
                new ApiResponse(
                        status.name(),
                        "Request rejected successfully"
                )
        );
    }

}

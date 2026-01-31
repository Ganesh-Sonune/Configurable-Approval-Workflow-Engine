package com.example.workflow.repository;

import com.example.workflow.domain.entity.ApprovalStep;
import com.example.workflow.domain.enums.RequestType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {

    List<ApprovalStep> findByRequestTypeOrderByStepOrderAsc(RequestType requestType);
}

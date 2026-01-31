package com.example.workflow.domain.entity;

import com.example.workflow.domain.enums.RequestType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "approval_steps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestType requestType;

    @Column(nullable = false)
    private Integer stepOrder;

    @Column(nullable = false)
    private String role;
}

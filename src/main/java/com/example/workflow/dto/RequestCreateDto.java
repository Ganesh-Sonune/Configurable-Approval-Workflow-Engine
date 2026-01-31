package com.example.workflow.dto;

import com.example.workflow.domain.enums.RequestType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestCreateDto {

    @NotNull
    private RequestType type;
}

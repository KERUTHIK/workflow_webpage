package com.workflow.workflow_platform.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmployeeResponse {

    private Long id;
    private String name;
    private String email;
}

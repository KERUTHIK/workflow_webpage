package com.workflow.workflow_platform.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WorkflowResponse {

    private Long id;
    private String name;
    private String description;
    private String status;
    private String assignedTo;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
}

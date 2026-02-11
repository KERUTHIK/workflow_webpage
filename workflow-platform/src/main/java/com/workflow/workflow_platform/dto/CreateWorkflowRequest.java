package com.workflow.workflow_platform.dto;

import lombok.*;

@Getter
@Setter
public class CreateWorkflowRequest {

    private String name;
    private String description;
    private Long assignedToId;
}

package com.workflow.workflow_platform.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashboardResponse {

    private long totalWorkflows;
    private long approved;
    private long rejected;
    private long draft;
    private long submitted;

}

package com.workflow.workflow_platform.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ManagerWithEmployeesResponse {

    private Long managerId;
    private String managerName;
    private String managerEmail;
    private List<EmployeeResponse> employees;
}

package com.workflow.workflow_platform.controller;

import com.workflow.workflow_platform.dto.CreateWorkflowRequest;
import com.workflow.workflow_platform.dto.DashboardResponse;
import com.workflow.workflow_platform.dto.WorkflowResponse;
import com.workflow.workflow_platform.entity.User;
import com.workflow.workflow_platform.entity.Workflow;
import com.workflow.workflow_platform.repository.UserRepository;
import com.workflow.workflow_platform.service.WorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workflows")
public class WorkflowController {

    private final UserRepository userRepository;
    private final WorkflowService workflowService;


    public WorkflowController(UserRepository userRepository, WorkflowService workflowService) {
        this.userRepository = userRepository;
        this.workflowService = workflowService;
    }

    @PostMapping
    public WorkflowResponse createWorkflow(@RequestBody CreateWorkflowRequest request) {
        return workflowService.createWorkflow(request);
    }

    @GetMapping
    public List<WorkflowResponse> getAllWorkflows() {
        return workflowService.getAllWorkflowsForAdminOrManager();
    }

    @GetMapping("/employee/{id}")
    public List<WorkflowResponse> getWorkflowsByEmployee(@PathVariable Long id) {
        return workflowService.getWorkflowsByEmployee(id);
    }

    @PutMapping("/{id}/submit")
    public WorkflowResponse submitWorkflow(@PathVariable Long id) {
        return workflowService.submitWorkflow(id);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<WorkflowResponse> approve(@PathVariable Long id) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User manager = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(
                workflowService.approveWorkflow(id)
        );
    }


    @PutMapping("/{id}/reject")
    public ResponseEntity<WorkflowResponse> reject(@PathVariable Long id,
                                                   @RequestBody String remarks) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User manager = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(
                workflowService.rejectWorkflow(id, remarks)
        );
    }

    @GetMapping("/pending")
    public List<WorkflowResponse> getPending() {
        return workflowService.getPendingWorkflows();
    }

    @GetMapping("/manager/pending")
    public List<WorkflowResponse> getPendingForManager() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        User manager = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return workflowService.getPendingWorkflows();
    }

    @GetMapping("/{id}")
    public WorkflowResponse getWorkflowById(@PathVariable Long id) {
        return workflowService.getWorkflowById(id);
    }


    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return workflowService.getDashboardData();
    }


}

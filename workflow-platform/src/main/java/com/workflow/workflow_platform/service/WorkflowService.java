package com.workflow.workflow_platform.service;

import com.workflow.workflow_platform.dto.CreateWorkflowRequest;
import com.workflow.workflow_platform.dto.DashboardResponse;
import com.workflow.workflow_platform.dto.WorkflowResponse;
import com.workflow.workflow_platform.entity.User;
import com.workflow.workflow_platform.entity.Workflow;
import com.workflow.workflow_platform.exception.ResourceNotFoundException;
import com.workflow.workflow_platform.repository.UserRepository;
import com.workflow.workflow_platform.repository.WorkflowRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.workflow.workflow_platform.entity.WorkflowStatus;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WorkflowService {

    private final UserRepository userRepository;
    private final WorkflowRepository workflowRepository;

    public WorkflowService(UserRepository userRepository, WorkflowRepository workflowRepository) {
        this.userRepository = userRepository;
        this.workflowRepository = workflowRepository;
    }

    public WorkflowResponse createWorkflow(CreateWorkflowRequest request) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        User employee = userRepository.findById(request.getAssignedToId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Workflow workflow = Workflow.builder()
                .name(request.getName())
                .description(request.getDescription())
                .createdBy(admin)
                .assignedTo(employee)
                .status(WorkflowStatus.DRAFT)
                .createdAt(LocalDateTime.now())
                .build();

        Workflow saved = workflowRepository.save(workflow);
        return mapToResponse(saved);

    }

    public List<WorkflowResponse> getWorkflowsByEmployee(Long employeeId) {

        List<Workflow> workflows =
                workflowRepository.findByAssignedToWithUser(employeeId);

        return workflows.stream()
                .map(workflow -> WorkflowResponse.builder()
                        .id(workflow.getId())
                        .name(workflow.getName())
                        .description(workflow.getDescription())
                        .status(workflow.getStatus().name())
                        .assignedTo(
                                workflow.getAssignedTo() != null
                                        ? workflow.getAssignedTo().getName()
                                        : null
                        )
                        .submittedAt(workflow.getSubmittedAt())
                        .approvedAt(workflow.getApprovedAt())
                        .build())
                .toList();
    }


    public WorkflowResponse submitWorkflow(Long workflowId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User employee = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Workflow not found with id: " + workflowId));

        // 🔐 Check ownership
        if (!workflow.getAssignedTo().getId().equals(employee.getId())) {
            throw new RuntimeException("You are not allowed to submit this workflow");
        }

        if (workflow.getStatus() != WorkflowStatus.DRAFT) {
            throw new RuntimeException("Only DRAFT workflows can be submitted");
        }

        workflow.setStatus(WorkflowStatus.SUBMITTED);
        workflow.setSubmittedAt(LocalDateTime.now());

        Workflow saved = workflowRepository.save(workflow);
        return mapToResponse(saved);

    }


    public WorkflowResponse approveWorkflow(Long workflowId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User manager = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Workflow not found with id: " + workflowId));

        if (workflow.getStatus() != WorkflowStatus.SUBMITTED) {
            throw new RuntimeException("Only submitted workflows can be approved");
        }

        workflow.setStatus(WorkflowStatus.APPROVED);
        workflow.setApprovedBy(manager);
        workflow.setApprovedAt(LocalDateTime.now());

        Workflow saved = workflowRepository.save(workflow);
        return mapToResponse(saved);

    }



    public WorkflowResponse rejectWorkflow(Long workflowId, String remarks) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User manager = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Workflow not found with id: " + workflowId));

        if (workflow.getStatus() != WorkflowStatus.SUBMITTED) {
            throw new RuntimeException("Only submitted workflows can be rejected");
        }

        workflow.setStatus(WorkflowStatus.REJECTED);
        workflow.setApprovedBy(manager);
        workflow.setApprovedAt(LocalDateTime.now());
        workflow.setManagerRemarks(remarks);

        Workflow saved = workflowRepository.save(workflow);
        return mapToResponse(saved);
    }

    public DashboardResponse getDashboardData() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Workflow> workflows;

        // 🔹 If ADMIN → see ALL workflows
        if (user.getRole() == User.Role.ADMIN) {
            workflows = workflowRepository.findAll();
        }

        // 🔹 If MANAGER → see only their employees' workflows
        else if (user.getRole() == User.Role.MANAGER) {
            workflows = workflowRepository.findByAssignedTo_Manager(user);
        }

        else {
            throw new RuntimeException("Access denied");
        }

        long total = workflows.size();

        long approved = workflows.stream()
                .filter(w -> w.getStatus() == WorkflowStatus.APPROVED)
                .count();

        long rejected = workflows.stream()
                .filter(w -> w.getStatus() == WorkflowStatus.REJECTED)
                .count();

        long draft = workflows.stream()
                .filter(w -> w.getStatus() == WorkflowStatus.DRAFT)
                .count();

        long submitted = workflows.stream()
                .filter(w -> w.getStatus() == WorkflowStatus.SUBMITTED)
                .count();

        return DashboardResponse.builder()
                .totalWorkflows(total)
                .approved(approved)
                .rejected(rejected)
                .draft(draft)
                .submitted(submitted)
                .build();
    }


    private WorkflowResponse mapToResponse(Workflow workflow) {
        return WorkflowResponse.builder()
                .id(workflow.getId())
                .name(workflow.getName())
                .description(workflow.getDescription())
                .status(workflow.getStatus().name())
                .assignedTo(
                        workflow.getAssignedTo() != null
                                ? workflow.getAssignedTo().getName()
                                : null
                )
                .submittedAt(workflow.getSubmittedAt())
                .approvedAt(workflow.getApprovedAt())
                .build();
    }

    public List<WorkflowResponse> getPendingWorkflows() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Workflow> workflows;

        // 👑 ADMIN → see ALL submitted (pending approval) workflows
        if (user.getRole() == User.Role.ADMIN) {
            workflows = workflowRepository
                    .findByStatus(WorkflowStatus.SUBMITTED);
        }

        // 🧑‍💼 MANAGER → see only their team’s submitted workflows
        else if (user.getRole() == User.Role.MANAGER) {
            workflows = workflowRepository
                    .findByAssignedTo_ManagerAndStatus(
                            user,
                            WorkflowStatus.SUBMITTED
                    );
        }

        else {
            throw new RuntimeException("Access denied");
        }

        return workflows.stream()
                .map(this::mapToResponse)
                .toList();
    }


    public WorkflowResponse getWorkflowById(Long id) {

        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Workflow not found"));

        return mapToResponse(workflow);
    }

    public List<WorkflowResponse> getAllWorkflowsForAdminOrManager() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Workflow> workflows;

        if (user.getRole() == User.Role.ADMIN) {
            workflows = workflowRepository.findAll();
        }
        else if (user.getRole() == User.Role.MANAGER) {
            workflows = workflowRepository.findByAssignedTo_Manager(user);
        }
        else {
            throw new RuntimeException("Access denied");
        }

        return workflows.stream()
                .map(this::mapToResponse)
                .toList();
    }

}

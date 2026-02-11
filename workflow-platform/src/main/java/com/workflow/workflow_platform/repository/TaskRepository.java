package com.workflow.workflow_platform.repository;

import com.workflow.workflow_platform.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByWorkflowId(Long workflowId);

    List<Task> findByAssignedTo(Long employeeId);

}

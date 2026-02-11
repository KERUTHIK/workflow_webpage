package com.workflow.workflow_platform.repository;

import com.workflow.workflow_platform.dto.WorkflowResponse;
import com.workflow.workflow_platform.entity.Workflow;
import com.workflow.workflow_platform.entity.WorkflowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import com.workflow.workflow_platform.entity.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    @Query("SELECT w FROM Workflow w JOIN FETCH w.assignedTo WHERE w.assignedTo.id = :id")
    List<Workflow> findByAssignedToWithUser(@Param("id") Long id);


    List<Workflow> findByStatus(WorkflowStatus status);

    List<Workflow> findByAssignedTo_ManagerAndStatus(
            User manager,
            WorkflowStatus status
    );

    List<Workflow> findByAssignedTo_Manager(User manager);

    @Query("""
       SELECT w FROM Workflow w
       WHERE w.status = :status
       AND w.assignedTo.manager.id = :managerId
       """)
    List<Workflow> findPendingForManager(
            @Param("status") WorkflowStatus status,
            @Param("managerId") Long managerId
    );



    long countByStatus(WorkflowStatus status);
}

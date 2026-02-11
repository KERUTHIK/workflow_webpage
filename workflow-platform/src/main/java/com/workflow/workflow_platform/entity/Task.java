package com.workflow.workflow_platform.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long workflowId;

    private String taskName;

    private Long assignedTo;   // Employee ID

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime deadline;

    private String comments;

    public enum Status {
        PENDING,
        IN_PROGRESS,
        COMPLETED
    }
}

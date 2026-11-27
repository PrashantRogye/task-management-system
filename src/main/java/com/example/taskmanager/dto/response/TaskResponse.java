
package com.example.taskmanager.dto.response;

import com.example.taskmanager.enums.TaskPriority;
import com.example.taskmanager.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(

        Long id,

        String title,

        String description,

        TaskStatus status,

        TaskPriority priority,

        LocalDate dueDate,

        Long createdById,

        String createdByName,

        Long assignedToId,

        String assignedToName,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}

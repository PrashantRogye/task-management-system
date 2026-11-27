
package com.example.taskmanager.dto.request;

import com.example.taskmanager.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(

        @NotNull(message = "Task status is required")
        TaskStatus status

) {}


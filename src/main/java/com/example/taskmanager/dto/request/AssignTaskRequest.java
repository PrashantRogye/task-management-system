
package com.example.taskmanager.dto.request;

import jakarta.validation.constraints.NotNull;

public record AssignTaskRequest(

        @NotNull(message = "Assigned user ID is required")
        Long assignedToId

) {}



package com.example.taskmanager.dto.request;

import com.example.taskmanager.enums.TaskPriority;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UpdateTaskRequest(

        @NotBlank(message = "Task title is required")
        @Size(max = 150)
        String title,

        String description,

        TaskPriority priority,

        LocalDate dueDate

) {}

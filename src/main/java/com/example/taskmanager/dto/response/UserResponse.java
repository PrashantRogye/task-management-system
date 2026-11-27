
package com.example.taskmanager.dto.response;

import com.example.taskmanager.enums.Role;
import java.time.LocalDateTime;

public record UserResponse(

        Long id,
        String name,
        String email,
        Role role,
        Boolean isActive,
        LocalDateTime createdAt

) {}


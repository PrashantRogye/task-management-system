
package com.example.taskmanager.dto.response;

public record AuthResponse(

        String accessToken,
        String tokenType,
        long expiresIn

) {}


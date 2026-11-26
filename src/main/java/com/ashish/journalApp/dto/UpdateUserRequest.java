package com.ashish.journalApp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Email(message = "Invalid email format")
        String email,

        @Size(min = 6, max = 72, message = "Password must be between 6 and 72 characters")
        String password,

        @Size(max = 100, message = "City name cannot exceed 100 characters")
        String city,

        Boolean sentimentAnalysis
) {
}
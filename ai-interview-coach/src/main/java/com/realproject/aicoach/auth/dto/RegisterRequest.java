package com.realproject.aicoach.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "username must not be blank")
        @Pattern(regexp = "^[A-Za-z0-9_]{3,20}$",
                message = "username must contain 3-20 letters, numbers or underscores")
        String username,

        @NotBlank(message = "email must not be blank")
        @Email(message = "email format is invalid")
        @Size(max = 255, message = "email must not exceed 255 characters")
        String email,

        @NotBlank(message = "password must not be blank")
        @Size(min = 8, max = 64, message = "password length must be between 8 and 64")
        String password
) {
}

package com.panalsuite.userservice.dto;

import com.panalsuite.userservice.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body used to create or update a user. */
public record UserRequest(
        @NotBlank @Email String email,
        @NotBlank String name,
        @NotNull Role role,
        @NotBlank @Size(min = 8) String password
) {
}

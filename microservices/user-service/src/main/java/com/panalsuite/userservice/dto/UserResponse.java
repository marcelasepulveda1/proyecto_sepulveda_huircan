package com.panalsuite.userservice.dto;

import com.panalsuite.userservice.model.AppUser;
import com.panalsuite.userservice.model.Role;

/** What the API returns: never includes the password. */
public record UserResponse(Long id, String email, String name, Role role) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getRole());
    }
}

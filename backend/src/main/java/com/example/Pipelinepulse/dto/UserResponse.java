package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Role;
import com.example.Pipelinepulse.entity.User;

public record UserResponse(Long id, String name, String email, Role role, boolean active) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.isActive());
    }
}

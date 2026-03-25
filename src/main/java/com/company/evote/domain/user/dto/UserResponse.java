package com.company.evote.domain.user.dto;

import com.company.evote.domain.user.User;

public record UserResponse(
        Long id,
        String name,
        String nickname,
        String email,
        String picture,
        String role
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getNickname(),
                user.getEmail(),
                user.getPicture() != null ? user.getPicture() : "",
                user.getRoleKey()
        );
    }
}

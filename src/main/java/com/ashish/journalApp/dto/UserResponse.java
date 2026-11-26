package com.ashish.journalApp.dto;

import com.ashish.journalApp.entity.User;

import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(
        String id,
        String userName,
        String email,
        String city,
        boolean sentimentAnalysis,
        List<String> roles,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId() != null ? user.getId().toHexString() : null,
                user.getUserName(),
                user.getEmail(),
                user.getCity(),
                user.isSentimentAnalysis(),
                user.getRoles() != null ? List.copyOf(user.getRoles()) : List.of(),
                user.getCreatedAt()
        );
    }
}
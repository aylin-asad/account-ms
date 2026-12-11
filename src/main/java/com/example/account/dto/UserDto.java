package com.example.account.dto;

import com.example.account.entity.*;
import java.time.Instant;
public record UserDto(Long id,String firstName,String lastName,String email,Role role,Instant createdAt) {
    public static UserDto from(User user) {
        return new UserDto(user.getId(),user.getFirstName(),user.getLastName(),user.getEmail(),user.getRole(),user.getCreatedAt());
    }
}
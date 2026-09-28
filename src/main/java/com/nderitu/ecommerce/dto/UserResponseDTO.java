package com.nderitu.ecommerce.dto;

import com.nderitu.ecommerce.enums.UserRole;

import java.time.Instant;


public record UserResponseDTO(
        Long id,
        String email,
        String name,
        UserRole userRole,
        Instant createdOn) {
}




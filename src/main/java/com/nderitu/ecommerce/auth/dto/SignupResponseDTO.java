package com.nderitu.ecommerce.auth.dto;

import com.nderitu.ecommerce.enums.UserRole;

import java.time.Instant;


public record SignupResponseDTO(
        Long id,
        String email,
        String name,
        UserRole userRole,
        Instant createdOn) {
}




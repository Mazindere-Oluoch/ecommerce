package com.nderitu.ecommerce.auth.dto;

import com.nderitu.ecommerce.enums.UserRole;

public record LoginResponseDTO(
        String token,
        Long userId,
        String email,
        String name,
        UserRole role
) {
}

package com.nderitu.ecommerce.dto;

import com.nderitu.ecommerce.enums.UserRole;

public record LoginResponseDTO(
        String token,
        Long userId,
        String email,
        String name,
        UserRole role
) {
}

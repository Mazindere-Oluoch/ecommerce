package com.nderitu.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryDTO(
        Long id,

        @NotBlank(message = "Category Name is required")
        String categoryName,

        String categoryDescription) {
}


package com.nderitu.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

public record UploadUrlRequestDTO(@NotBlank String contentType) {
}


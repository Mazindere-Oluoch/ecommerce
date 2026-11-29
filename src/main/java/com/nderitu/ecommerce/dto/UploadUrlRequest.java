package com.nderitu.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

public record UploadUrlRequest(@NotBlank String contentType) {
}


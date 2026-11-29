package com.nderitu.ecommerce.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ProductDTO(

        Long id,

        @NotBlank(message = "Product name is required")
        String productName,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be positive")
        BigDecimal price,

        @NotBlank(message = "Description is required")
        String description,

        String productImgUrl, // for output/response
        String productImgKey, // for input/request

        @NotNull(message = "Category is required")
        Long category,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than 0")
        Long quantity) {
}

package com.nderitu.ecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

        String productImgUrl,

        @NotNull(message = "Category is required")
        Long category,

        @NotNull(message = "Quantity is required")
        @Min(value = 0, message = "Quantity must be non negative")
        Long quantity) {
}

package com.nderitu.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequestDTO(//todo create validation exception

                               @NotBlank(message = "Email is required")
                               @Email(message = "Enter valid email")
                               @Size(min = 8, max = 100, message = "Email must be between 8 and 100 characters")
                               String email,

                               @NotBlank(message = "Password is required")
                               @Size(min = 4, message = "Password minimum length is 4 characters")
                               String password,

                               @NotBlank(message = "Name is required")
                               @Size(min = 4, max = 100, message = "Name must be between 4 and 100 characters")
                               String name

) {
}

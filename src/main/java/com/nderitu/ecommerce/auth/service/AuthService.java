package com.nderitu.ecommerce.auth.service;

import com.nderitu.ecommerce.dto.LoginResponseDTO;
import com.nderitu.ecommerce.dto.LoginRequestDTO;
import com.nderitu.ecommerce.dto.SignupRequestDTO;
import com.nderitu.ecommerce.dto.UserResponseDTO;
import jakarta.validation.Valid;

public interface AuthService {

    UserResponseDTO createUser(SignupRequestDTO signupRequest);

    LoginResponseDTO login(@Valid LoginRequestDTO loginRequest);
}

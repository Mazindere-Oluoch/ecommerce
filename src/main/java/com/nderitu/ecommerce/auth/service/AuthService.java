package com.nderitu.ecommerce.auth.service;

import com.nderitu.ecommerce.auth.dto.LoginResponseDTO;
import com.nderitu.ecommerce.auth.dto.LoginRequestDTO;
import com.nderitu.ecommerce.auth.dto.SignupRequestDTO;
import com.nderitu.ecommerce.auth.dto.SignupResponseDTO;
import jakarta.validation.Valid;

public interface AuthService {

    SignupResponseDTO createUser(SignupRequestDTO signupRequest);

    LoginResponseDTO login(@Valid LoginRequestDTO loginRequest);
}

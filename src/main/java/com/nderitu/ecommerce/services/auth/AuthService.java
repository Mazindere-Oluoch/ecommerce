package com.nderitu.ecommerce.services.auth;

import com.nderitu.ecommerce.dto.SignupRequestDTO;
import com.nderitu.ecommerce.dto.UserResponseDTO;

public interface AuthService {

    UserResponseDTO createUser(SignupRequestDTO signupRequest);

}

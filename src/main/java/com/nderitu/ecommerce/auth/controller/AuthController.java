package com.nderitu.ecommerce.auth.controller;

import com.nderitu.ecommerce.dto.LoginRequestDTO;
import com.nderitu.ecommerce.dto.LoginResponseDTO;
import com.nderitu.ecommerce.dto.SignupRequestDTO;
import com.nderitu.ecommerce.dto.UserResponseDTO;
import com.nderitu.ecommerce.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/sign-up")
    public ResponseEntity<UserResponseDTO> signup(@Valid
                                                  @RequestBody SignupRequestDTO signupRequest) {
        UserResponseDTO createdUser = authService.createUser(signupRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid
                                                  @RequestBody LoginRequestDTO loginRequest) {
        LoginResponseDTO response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }
}




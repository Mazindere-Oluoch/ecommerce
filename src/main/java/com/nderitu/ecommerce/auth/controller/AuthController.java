package com.nderitu.ecommerce.auth.controller;

import com.nderitu.ecommerce.auth.dto.LoginRequestDTO;
import com.nderitu.ecommerce.auth.dto.LoginResponseDTO;
import com.nderitu.ecommerce.auth.dto.SignupRequestDTO;
import com.nderitu.ecommerce.auth.dto.SignupResponseDTO;
import com.nderitu.ecommerce.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Slf4j
public class AuthController { //todo- handle token expiration
    private final AuthService authService;
    private int loginAttempts = 0;

    @PostMapping("/sign-up")
    public ResponseEntity<SignupResponseDTO> signup(@Valid
                                                  @RequestBody SignupRequestDTO signupRequest) {
        SignupResponseDTO createdUser = authService.createUser(signupRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid
                                                  @RequestBody LoginRequestDTO loginRequest) {
        loginAttempts++;
        log.info("login request made to: {} attempt: {}", AuthController.class.getName(), loginAttempts);
        LoginResponseDTO response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }
}




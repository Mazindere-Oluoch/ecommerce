package com.nderitu.ecommerce.auth.service;

import com.nderitu.ecommerce.auth.jwt.JwtUtil;
import com.nderitu.ecommerce.auth.dto.LoginRequestDTO;
import com.nderitu.ecommerce.auth.dto.LoginResponseDTO;
import com.nderitu.ecommerce.auth.dto.SignupRequestDTO;
import com.nderitu.ecommerce.auth.dto.SignupResponseDTO;
import com.nderitu.ecommerce.entity.User;
import com.nderitu.ecommerce.enums.UserRole;
import com.nderitu.ecommerce.exceptions.ConflictException;
import com.nderitu.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j

public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    @Override
    public SignupResponseDTO createUser(SignupRequestDTO signupRequest) {
        if (userRepository.existsByEmailIgnoreCase(signupRequest.email().trim())) {
            throw new ConflictException(signupRequest.email() + " already exists");
        }

        User user = new User();
        user.setEmail(signupRequest.email().trim());
        user.setName(signupRequest.name().trim());
        user.setPassword(passwordEncoder.encode(signupRequest.password().trim()));
        user.setRole(UserRole.CUSTOMER);

        User savedUser = userRepository.save(user);
        log.info("created user of ID: {}, ", savedUser.getId());

        return mapToUser(savedUser);
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO loginRequest) {
        //authenticate credentials
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email().trim(),
                        loginRequest.password())
        );

        //fetch user details from DB
        User user = userRepository.findByEmailIgnoreCase(loginRequest.email().trim())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        //generate JWT token
        String jwtToken = jwtUtil.generateToken(user.getEmail());
        return new LoginResponseDTO(jwtToken,
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole());
    }


    //map Entity to Response DTO
    private SignupResponseDTO mapToUser(User user) {
        return new SignupResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getCreatedOn()
        );
    }
}



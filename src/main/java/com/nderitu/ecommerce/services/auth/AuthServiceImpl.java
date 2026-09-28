package com.nderitu.ecommerce.services.auth;

import com.nderitu.ecommerce.dto.SignupRequestDTO;
import com.nderitu.ecommerce.dto.UserResponseDTO;
import com.nderitu.ecommerce.entity.User;
import com.nderitu.ecommerce.enums.UserRole;
import com.nderitu.ecommerce.exceptions.ConflictException;
import com.nderitu.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor

public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDTO createUser(SignupRequestDTO signupRequest) {
        if (userRepository.existsByEmailIgnoreCase(signupRequest.email().trim())) {
            throw new ConflictException(signupRequest.email() + " already exists");
        }

        User user = new User();
        user.setEmail(signupRequest.email().trim());
        user.setName(signupRequest.name().trim());
        user.setPassword(passwordEncoder.encode(signupRequest.password().trim()));
        user.setRole(UserRole.CUSTOMER);

        User savedUser = userRepository.save(user);

        return mapToUser(savedUser);
    }

    //map Entity to Response DTO
    private UserResponseDTO mapToUser(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getCreatedOn()
        );
    }


}

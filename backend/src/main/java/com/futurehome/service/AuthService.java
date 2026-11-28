package com.futurehome.service;

import com.futurehome.constant.UserRole;
import com.futurehome.constant.UserStatus;
import com.futurehome.dto.AuthResponse;
import com.futurehome.dto.LoginRequest;
import com.futurehome.dto.RegisterRequest;
import com.futurehome.dto.UserDto;
import com.futurehome.entity.User;
import com.futurehome.exception.BadRequestException;
import com.futurehome.exception.UnauthorizedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service
 * 
 * Handles user authentication, registration, and token management
 */
@Service
@Transactional
public class AuthService {

    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserService userService, JwtService jwtService, 
                      PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse login(LoginRequest request) {
        // Authenticate user
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Load user details
        User user = userService.findByEmail(request.getEmail());
        
        if (!user.isEnabled()) {
            throw new UnauthorizedException("Account is not active or email not verified");
        }

        // Generate tokens
        String token = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new AuthResponse(
            token, 
            refreshToken, 
            jwtService.getJwtExpiration(),
            convertToDto(user)
        );
    }

    public AuthResponse register(RegisterRequest request) {
        // Check if user already exists
        if (userService.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        // Create new user
        User user = User.builder()
            .email(request.getEmail())
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .phone(request.getPhone())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .role(UserRole.CUSTOMER)
            .status(UserStatus.ACTIVE)
            .emailVerified(true) // For demo purposes, set to true
            .build();

        user = userService.save(user);

        // Generate tokens
        String token = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new AuthResponse(
            token, 
            refreshToken, 
            jwtService.getJwtExpiration(),
            convertToDto(user)
        );
    }

    public AuthResponse refreshToken(String refreshToken) {
        try {
            if (!jwtService.isTokenValid(refreshToken)) {
                throw new UnauthorizedException("Invalid refresh token");
            }

            String email = jwtService.extractEmail(refreshToken);
            User user = userService.findByEmail(email);

            if (!user.isEnabled()) {
                throw new UnauthorizedException("Account is not active");
            }

            String newToken = jwtService.generateToken(user);
            String newRefreshToken = jwtService.generateRefreshToken(user);

            return new AuthResponse(
                newToken, 
                newRefreshToken, 
                jwtService.getJwtExpiration(),
                convertToDto(user)
            );
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid refresh token");
        }
    }

    private UserDto convertToDto(User user) {
        return new UserDto(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getPhone(),
            user.getRole(),
            user.getStatus(),
            user.getEmailVerified(),
            user.getAvatarUrl(),
            user.getCreatedAt()
        );
    }
}
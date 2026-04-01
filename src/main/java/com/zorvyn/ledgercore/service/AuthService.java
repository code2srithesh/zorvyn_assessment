package com.zorvyn.ledgercore.service;

import com.zorvyn.ledgercore.dto.request.AuthRequest;
import com.zorvyn.ledgercore.dto.response.AuthResponse;
import com.zorvyn.ledgercore.entity.User;
import com.zorvyn.ledgercore.entity.UserStatus;
import com.zorvyn.ledgercore.exception.UnauthorizedActionException;
import com.zorvyn.ledgercore.repository.UserRepository;
import com.zorvyn.ledgercore.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new UnauthorizedActionException("User account is inactive");
        }

        String jwtToken = jwtService.generateToken(user);

        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }
}
package com.eventhub.controller;

import com.eventhub.dto.ApiResponse;
import com.eventhub.dto.LoginRequest;
import com.eventhub.dto.SignupRequest;
import com.eventhub.model.User;
import com.eventhub.security.JwtProvider;
import com.eventhub.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AuthService authService;
    private final JwtProvider jwtProvider;

    public AuthController(AuthenticationManager authenticationManager, AuthService authService, JwtProvider jwtProvider) {
        this.authenticationManager = authenticationManager;
        this.authService = authService;
        this.jwtProvider = jwtProvider;
    }

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
            String token = jwtProvider.generateToken(authentication.getName());
            return ResponseEntity.ok(Map.of("accessToken", token, "tokenType", "Bearer"));
        } catch (AuthenticationException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Invalid username or password"));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        if (authService.usernameExists(signupRequest.getUsername())) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Username is already taken."));
        }
        if (authService.emailExists(signupRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Email is already in use."));
        }
        User savedUser = authService.registerUser(signupRequest).orElseThrow();
        return ResponseEntity.ok(new ApiResponse(true, "User registered successfully: " + savedUser.getUsername()));
    }
}

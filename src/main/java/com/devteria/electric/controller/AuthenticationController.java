package com.devteria.electric.controller;

import com.devteria.electric.dto.request.AuthenticationRequest;
import com.devteria.electric.dto.request.UserCreationRequest;
import com.devteria.electric.dto.response.AuthenticationResponse;
import com.devteria.electric.entity.InvalidatedToken;
import com.devteria.electric.repository.InvalidatedTokenRepository;
import com.devteria.electric.security.JwtTokenProvider;
import com.devteria.electric.service.AuthenticationService;
import com.devteria.electric.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserService userService;
    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final JwtTokenProvider jwtService;

    // Đăng nhập
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody @Valid AuthenticationRequest request) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }

    // Đăng ký
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid UserCreationRequest request) {
        userService.createUser(request);
        return ResponseEntity.ok("User registered successfully");
    }

    // Đăng xuất
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            InvalidatedToken invalidatedToken = new InvalidatedToken();
            invalidatedToken.setToken(token);
            invalidatedTokenRepository.save(invalidatedToken);
        }
        return ResponseEntity.ok("Logged out successfully");
    }
}


package com.devteria.electric.controller;

import com.devteria.electric.dto.request.AuthenticationRequest;
import com.devteria.electric.dto.request.UserCreationRequest;
import com.devteria.electric.dto.response.AuthenticationResponse;
import com.devteria.electric.service.AuthenticationService;
import com.devteria.electric.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserService userService;
    //  Đăng nhập
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody @Valid AuthenticationRequest request) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }
    // Đăng ký (tạo tài khoản)
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid UserCreationRequest request) {
        userService.createUser(request);
        return ResponseEntity.ok("User registered successfully");
    }


}

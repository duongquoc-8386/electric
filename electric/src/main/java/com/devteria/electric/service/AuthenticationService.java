package com.devteria.electric.service;

import com.devteria.electric.dto.request.AuthenticationRequest;
import com.devteria.electric.dto.response.AuthenticationResponse;
import com.devteria.electric.entity.User;
import com.devteria.electric.repository.UserRepository;
import com.devteria.electric.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtService;

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        //  So sánh đúng mật khẩu mã hóa
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        //  Tạo JWT token
        String token = jwtService.generateToken(user);

        return new AuthenticationResponse(token, user.getRole().getName());
    }
}

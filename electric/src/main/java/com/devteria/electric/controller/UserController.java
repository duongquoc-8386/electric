package com.devteria.electric.controller;

import com.devteria.electric.dto.request.UserCreationRequest;
import com.devteria.electric.dto.request.UserUpdateRequest;
import com.devteria.electric.entity.Role;
import com.devteria.electric.entity.User;
import com.devteria.electric.repository.RoleRepository;
import com.devteria.electric.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // Lấy danh sách tất cả user
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Thêm user hoặc technician
    @PostMapping
    public ResponseEntity<?> addUser(@Valid @RequestBody UserCreationRequest dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            return ResponseEntity.badRequest().body("Username đã tồn tại");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        // Lấy role theo tên
        Optional<Role> roleOpt = roleRepository.findByName(dto.getRole());
        if (roleOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Role không hợp lệ");
        }
        user.setRole(roleOpt.get());

        userRepository.save(user);
        return ResponseEntity.ok("User đã được tạo");
    }

    // Sửa user
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserUpdateRequest dto) {
        return userRepository.findById(id).map(user -> {
            if(dto.getPassword() != null && !dto.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            }
            if(dto.getRole() != null && !dto.getRole().isEmpty()) {
                roleRepository.findByName(dto.getRole()).ifPresent(user::setRole);
            }
            userRepository.save(user);
            return ResponseEntity.ok("User đã được cập nhật");
        }).orElse(ResponseEntity.notFound().build());
    }


    // Xóa user
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if(!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok("User đã được xóa");
    }
}

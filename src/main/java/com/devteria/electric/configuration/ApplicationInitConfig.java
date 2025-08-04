package com.devteria.electric.configuration;

import com.devteria.electric.entity.TierConfig;
import com.devteria.electric.entity.User;
import com.devteria.electric.entity.Role;
import com.devteria.electric.repository.RoleRepository;
import com.devteria.electric.repository.TierRepository;
import com.devteria.electric.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@EnableAsync

public class ApplicationInitConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TierRepository tierRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {  initRoles();
        initUsers();
        initTierConfig();
    }
    private void initRoles() {
        if (roleRepository.findByName("USER").isEmpty()) {
            roleRepository.save(new Role(null, "USER"));
        }
        if (roleRepository.findByName("TECHNICIAN").isEmpty()) {
            roleRepository.save(new Role(null, "TECHNICIAN"));
        }
        if (roleRepository.findByName("ADMIN").isEmpty()) {
            roleRepository.save(new Role(null, "ADMIN"));
        }
    }

    private void initUsers() {
        Role userRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(new Role(null, "USER")));

        Role technicianRole = roleRepository.findByName("TECHNICIAN")
                .orElseGet(() -> roleRepository.save(new Role(null, "TECHNICIAN")));

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> roleRepository.save(new Role(null, "ADMIN")));

        if (!userRepository.existsByUsername("user1")) {
            userRepository.save(User.builder()
                    .username("user1")
                    .password(passwordEncoder.encode("12345678"))
                    .role(userRole)
                    .build());
        }

        if (!userRepository.existsByUsername("tech1")) {
            userRepository.save(User.builder()
                    .username("tech1")
                    .password(passwordEncoder.encode("123456"))
                    .role(technicianRole)
                    .build());
        }

            if (!userRepository.existsByUsername("admin1")) {
                userRepository.save(User.builder()
                        .username("admin1")
                        .password(passwordEncoder.encode("admin123"))
                        .role(technicianRole)
                        .build());
        }
    }

    private void initTierConfig() {
        if (tierRepository.count() == 0) {
            List<TierConfig> tiers = List.of(
                    new TierConfig(null, 0, 50, 1800.0),
                    new TierConfig(null, 50, 100, 2000.0),
                    new TierConfig(null, 100, 200, 2500.0),
                    new TierConfig(null, 200, null, 3000.0)
            );
            tierRepository.saveAll(tiers);
        }
    }
}

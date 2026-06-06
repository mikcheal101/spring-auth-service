package com.mikkytrionze.auth.infrastructure.database;

import com.mikkytrionze.auth.application.models.User;
import com.mikkytrionze.auth.application.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class Seeder {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedSuperAdmin(UserRepository userRepository) {
        return args -> {
            if (userRepository.findByUsername("super-admin").isEmpty()) {
                User user = User.builder()
                        .username("super-admin")
                        .password(passwordEncoder.encode("super-admin"))
                        .build();
                userRepository.save(user);
                log.info("Super admin seed saved!");
            }
        };
    }
}

package com.portfolio.orderflow_api.config;

import com.portfolio.orderflow_api.model.AppUser;
import com.portfolio.orderflow_api.model.Role;
import com.portfolio.orderflow_api.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("admin@orderflow.com")) {
                userRepository.save(new AppUser("admin@orderflow.com", passwordEncoder.encode("admin123"), Role.ADMIN));
            }
            if (!userRepository.existsByEmail("user@orderflow.com")) {
                userRepository.save(new AppUser("user@orderflow.com", passwordEncoder.encode("user123"), Role.USER));
            }
        };
    }
}

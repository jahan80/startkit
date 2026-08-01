package com.jahan.starterkit.shared.config;

import com.jahan.starterkit.modules.user.entity.User;
import com.jahan.starterkit.modules.user.enums.Role;
import com.jahan.starterkit.modules.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!test")
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner init(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            log.info("========== DATA INITIALIZER START ==========");

            try {
                // بررسی اینکه جدول وجود دارد
                long count = userRepository.count();
                log.info("Current user count: {}", count);

                // ایجاد کاربر Admin
                if (!userRepository.findByUsername("admin").isPresent()) {
                    log.info("Creating admin user...");
                    User admin = new User();
                    admin.setUsername("admin");
                    admin.setEmail("admin@starterkit.com");  // ← اضافه شد
                    admin.setPassword(passwordEncoder.encode("12345678"));
                    admin.setRole(Role.ADMIN);
                    admin.setVerified(true);  // ← اضافه شد
                    admin.setCreatedAt(java.time.LocalDateTime.now());
                    userRepository.save(admin);
                    log.info("Admin user created successfully.");
                }

                // ایجاد کاربر نمونه
                if (!userRepository.findByUsername("user").isPresent()) {
                    log.info("Creating sample user...");
                    User user = new User();
                    user.setUsername("user");
                    user.setEmail("user@starterkit.com");  // ← اضافه شد
                    user.setPassword(passwordEncoder.encode("12345678"));
                    user.setRole(Role.USER);
                    user.setVerified(true);  // ← اضافه شد
                    user.setCreatedAt(java.time.LocalDateTime.now());
                    userRepository.save(user);
                    log.info("Sample user created successfully.");
                }

            } catch (DataAccessException e) {
                log.error("Database error: Table may not exist yet. {}", e.getMessage());
                log.info("Please wait for Hibernate to create tables, or run with ddl-auto=create");
            } catch (Exception e) {
                log.error("Failed to create initial data: {}", e.getMessage(), e);
            }

            log.info("========== DATA INITIALIZER END ==========");
        };
    }
}
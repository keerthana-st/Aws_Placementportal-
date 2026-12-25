package com.placementportal.config;

import com.placementportal.entity.Admin;
import com.placementportal.repository.AdminRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminDataInitializer.class);

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.seed-email:admin@placementportal.com}")
    private String adminEmail;

    @Value("${app.admin.seed-password:Admin@123}")
    private String adminPassword;

    public AdminDataInitializer(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (!adminRepository.existsByEmail(normalizedEmail)) {
            Admin admin = new Admin();
            admin.setFullName("Placement Portal Admin");
            admin.setEmail(normalizedEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole("ROLE_ADMIN");
            adminRepository.save(admin);
            logger.info("Default admin account created for {}", normalizedEmail);
        } else {
            logger.info("Admin account already exists for {}", normalizedEmail);
        }
    }
}


package com.placementportal.service;

import com.placementportal.dto.request.AdminLoginRequest;
import com.placementportal.dto.response.AdminLoginResponse;
import com.placementportal.entity.Admin;
import com.placementportal.repository.AdminRepository;
import com.placementportal.security.JwtService;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AdminAuthService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AdminLoginResponse login(AdminLoginRequest request) {

        // 1. Find admin using email
        String email = request.getEmail().trim().toLowerCase();

        Admin admin = adminRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email or password"
                        )
                );

        // 2. Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                admin.getPassword())) {

            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        // 3. Create admin UserDetails
        UserDetails userDetails = User.builder()
                .username(admin.getEmail())
                .password(admin.getPassword())
                .authorities("ROLE_ADMIN")
                .build();

        // 4. Generate JWT
        String token = jwtService.generateToken(userDetails);

        // 5. Return response
        return new AdminLoginResponse(
                admin.getId(),
                admin.getFullName(),
                admin.getEmail(),
                token,
                "ROLE_ADMIN",
                "Admin login successful"
        );
    }
}

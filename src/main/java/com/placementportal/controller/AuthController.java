package com.placementportal.controller;

import com.placementportal.dto.request.ChangePasswordRequest;
import com.placementportal.entity.Admin;
import com.placementportal.entity.Student;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.AdminRepository;
import com.placementportal.repository.StudentRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            StudentRepository studentRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Verify JWT and inspect current authenticated identity & role
    @GetMapping("/auth/me")
    public ResponseEntity<Map<String, Object>> me(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("UNKNOWN");

        return ResponseEntity.ok(Map.of(
                "email", authentication.getName(),
                "role", role,
                "authenticated", authentication.isAuthenticated()
        ));
    }

    @PostMapping("/students/change-password")
    public ResponseEntity<Map<String, String>> changeStudentPassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        validateNewPasswords(request);
        Student student = studentRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), student.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        student.setPassword(passwordEncoder.encode(request.getNewPassword()));
        studentRepository.save(student);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    @PostMapping("/admin/change-password")
    public ResponseEntity<Map<String, String>> changeAdminPassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        validateNewPasswords(request);
        Admin admin = adminRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), admin.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        admin.setPassword(passwordEncoder.encode(request.getNewPassword()));
        adminRepository.save(admin);
        return ResponseEntity.ok(Map.of("message", "Admin password updated successfully"));
    }

    private void validateNewPasswords(ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }
        if (request.getNewPassword().equals(request.getCurrentPassword())) {
            throw new IllegalArgumentException("New password must be different from the current password");
        }
    }
}


package com.placementportal.controller;

import com.placementportal.dto.request.AdminLoginRequest;
import com.placementportal.dto.response.AdminLoginResponse;
import com.placementportal.service.AdminAuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(
            AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    // Admin Login API
    @PostMapping("/login")
    public ResponseEntity<AdminLoginResponse> login(
            @Valid @RequestBody AdminLoginRequest request) {

        AdminLoginResponse response =
                adminAuthService.login(request);

        return ResponseEntity.ok(response);
    }
}

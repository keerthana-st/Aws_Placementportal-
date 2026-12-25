
package com.placementportal.controller;

import com.placementportal.dto.request.LoginRequest;
import com.placementportal.dto.response.LoginResponse;
import com.placementportal.service.StudentAuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentAuthController {

    private final StudentAuthService studentAuthService;

    // Constructor Injection
    public StudentAuthController(
            StudentAuthService studentAuthService
    ) {
        this.studentAuthService = studentAuthService;
    }

    // Student Login API
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        LoginResponse response =
                studentAuthService.login(request);

        return ResponseEntity.ok(response);
    }
}

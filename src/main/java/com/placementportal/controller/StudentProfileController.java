
package com.placementportal.controller;

import com.placementportal.dto.request.StudentProfileUpdateRequest;
import com.placementportal.dto.response.StudentProfileResponse;
import com.placementportal.service.StudentProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students/profile")
public class StudentProfileController {

    private final StudentProfileService studentProfileService;

    // Constructor injection
    public StudentProfileController(
            StudentProfileService studentProfileService) {

        this.studentProfileService = studentProfileService;
    }

    // 1. View logged-in student's profile
    @GetMapping
    public ResponseEntity<StudentProfileResponse> getStudentProfile(
            Authentication authentication) {

        String email = authentication.getName();

        StudentProfileResponse response =
                studentProfileService.getStudentProfile(email);

        return ResponseEntity.ok(response);
    }

    // 2. Update logged-in student's profile
    @PutMapping
    public ResponseEntity<StudentProfileResponse> updateStudentProfile(
            Authentication authentication,
            @Valid @RequestBody StudentProfileUpdateRequest request) {

        String email = authentication.getName();

        StudentProfileResponse response =
                studentProfileService.updateStudentProfile(
                        email,
                        request
                );

        return ResponseEntity.ok(response);
    }
}

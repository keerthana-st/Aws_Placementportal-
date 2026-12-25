package com.placementportal.controller;

import com.placementportal.dto.request.StudentRegistrationRequest;
import com.placementportal.dto.response.StudentRegistrationResponse;
import com.placementportal.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    // Constructor Injection
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Student Registration API
    @PostMapping("/register")
    public ResponseEntity<StudentRegistrationResponse> register(
            @Valid @RequestBody StudentRegistrationRequest request) {

        StudentRegistrationResponse response =
                studentService.registerStudent(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
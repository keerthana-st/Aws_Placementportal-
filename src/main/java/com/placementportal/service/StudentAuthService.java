package com.placementportal.service;

import com.placementportal.dto.request.LoginRequest;
import com.placementportal.dto.response.LoginResponse;
import com.placementportal.entity.Student;
import com.placementportal.repository.StudentRepository;
import com.placementportal.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class StudentAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final StudentRepository studentRepository;

    public StudentAuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            StudentRepository studentRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.studentRepository = studentRepository;
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        return new LoginResponse(
                "Login successful",
                token,
                student.getId(),
                student.getFullName(),
                student.getEmail(),
                "ROLE_STUDENT"
        );
    }
}

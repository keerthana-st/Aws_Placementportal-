package com.placementportal.service;

import com.placementportal.dto.request.StudentRegistrationRequest;
import com.placementportal.dto.response.StudentRegistrationResponse;
import com.placementportal.entity.Student;
import com.placementportal.exception.DuplicateResourceException;
import com.placementportal.repository.AdminRepository;
import com.placementportal.repository.StudentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(
            StudentRepository studentRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StudentRegistrationResponse registerStudent(StudentRegistrationRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        String email = request.getEmail().trim().toLowerCase();
        if (studentRepository.existsByEmail(email) || adminRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered");
        }

        String registerNumber = request.getRegisterNumber().trim();
        String collegeName = request.getCollegeName().trim();
        if (studentRepository.existsByRegisterNumberAndCollegeName(registerNumber, collegeName)) {
            throw new DuplicateResourceException("Register number already exists in this college");
        }

        if (request.getGraduationYear() <= request.getAdmissionYear()) {
            throw new IllegalArgumentException("Graduation year must be greater than admission year");
        }

        Student student = new Student();
        student.setFullName(request.getFullName().trim());
        student.setRegisterNumber(registerNumber);
        student.setEmail(email);
        student.setMobileNumber(request.getMobileNumber().trim());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setGender(request.getGender());
        student.setCity(request.getCity().trim());
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setCollegeName(collegeName);
        student.setDegree(request.getDegree());
        student.setDepartment(request.getDepartment());
        student.setAdmissionYear(request.getAdmissionYear());
        student.setGraduationYear(request.getGraduationYear());
        student.setTenthPercentage(request.getTenthPercentage());
        student.setTenthBoard(request.getTenthBoard());
        student.setTwelfthPercentage(request.getTwelfthPercentage());
        student.setTwelfthBoard(request.getTwelfthBoard());
        student.setCgpa(request.getCgpa());
        student.setCurrentSemester(request.getCurrentSemester());
        student.setActiveBacklogs(request.getActiveBacklogs());
        student.setArrearHistory(request.getArrearHistory());
        student.setEducationGapYears(request.getEducationGapYears());
        student.setLinkedInUrl(blankToNull(request.getLinkedInUrl()));
        student.setGithubUrl(blankToNull(request.getGithubUrl()));
        student.setActive(true);

        Student savedStudent = studentRepository.save(student);

        return new StudentRegistrationResponse(
                savedStudent.getId(),
                savedStudent.getFullName(),
                savedStudent.getEmail(),
                savedStudent.getCollegeName(),
                "Student registered successfully"
        );
    }

    private String blankToNull(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}

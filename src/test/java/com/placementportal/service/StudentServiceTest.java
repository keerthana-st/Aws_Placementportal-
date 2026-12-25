package com.placementportal.service;

import com.placementportal.dto.request.StudentRegistrationRequest;
import com.placementportal.dto.response.StudentRegistrationResponse;
import com.placementportal.entity.Student;
import com.placementportal.exception.DuplicateResourceException;
import com.placementportal.repository.AdminRepository;
import com.placementportal.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StudentServiceTest {

    private StudentRepository studentRepository;
    private AdminRepository adminRepository;
    private PasswordEncoder passwordEncoder;
    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        adminRepository = mock(AdminRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        studentService = new StudentService(studentRepository, adminRepository, passwordEncoder);
    }

    private StudentRegistrationRequest validRequest() {
        StudentRegistrationRequest req = new StudentRegistrationRequest();
        req.setFullName("Aarav Kumar");
        req.setRegisterNumber("REG2026001");
        req.setEmail("Aarav@College.edu");
        req.setMobileNumber("9876543210");
        req.setDateOfBirth(LocalDate.of(2004, 5, 10));
        req.setGender("Male");
        req.setCity("Chennai");
        req.setPassword("StrongPass@123");
        req.setConfirmPassword("StrongPass@123");
        req.setCollegeName("Anna Engineering College");
        req.setDegree("B.E");
        req.setDepartment("CSE");
        req.setAdmissionYear(2022);
        req.setGraduationYear(2026);
        req.setTenthPercentage(new BigDecimal("92.5"));
        req.setTenthBoard("CBSE");
        req.setTwelfthPercentage(new BigDecimal("90.0"));
        req.setTwelfthBoard("CBSE");
        req.setCgpa(new BigDecimal("8.75"));
        req.setCurrentSemester(8);
        req.setActiveBacklogs(0);
        req.setArrearHistory(0);
        req.setEducationGapYears(0);
        return req;
    }

    @Test
    void registerStudent_hashesPasswordAndNormalizesEmail() {
        StudentRegistrationRequest req = validRequest();
        when(studentRepository.existsByEmail("aarav@college.edu")).thenReturn(false);
        when(adminRepository.existsByEmail("aarav@college.edu")).thenReturn(false);
        when(studentRepository.existsByRegisterNumberAndCollegeName("REG2026001", "Anna Engineering College")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            assertEquals("aarav@college.edu", s.getEmail());
            assertTrue(passwordEncoder.matches("StrongPass@123", s.getPassword()));
            assertTrue(s.getActive());
            s.setId(42L);
            return s;
        });

        StudentRegistrationResponse resp = studentService.registerStudent(req);
        assertEquals(42L, resp.getStudentId());
        assertEquals("aarav@college.edu", resp.getEmail());
        assertEquals("Student registered successfully", resp.getMessage());
    }

    @Test
    void registerStudent_rejectsAdminEmailCollision() {
        StudentRegistrationRequest req = validRequest();
        req.setEmail("admin@placementportal.com");
        when(studentRepository.existsByEmail("admin@placementportal.com")).thenReturn(false);
        when(adminRepository.existsByEmail("admin@placementportal.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> studentService.registerStudent(req));
        verify(studentRepository, never()).save(any());
    }

    @Test
    void registerStudent_rejectsDuplicateRegisterNumberInSameCollege() {
        StudentRegistrationRequest req = validRequest();
        when(studentRepository.existsByEmail("aarav@college.edu")).thenReturn(false);
        when(adminRepository.existsByEmail("aarav@college.edu")).thenReturn(false);
        when(studentRepository.existsByRegisterNumberAndCollegeName("REG2026001", "Anna Engineering College")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> studentService.registerStudent(req));
    }

    @Test
    void registerStudent_rejectsPasswordMismatch() {
        StudentRegistrationRequest req = validRequest();
        req.setConfirmPassword("Different@123");
        assertThrows(IllegalArgumentException.class, () -> studentService.registerStudent(req));
    }
}

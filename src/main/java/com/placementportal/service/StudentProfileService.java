package com.placementportal.service;

import com.placementportal.dto.request.StudentProfileUpdateRequest;
import com.placementportal.dto.response.StudentProfileResponse;
import com.placementportal.entity.Student;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentProfileService {

    private final StudentRepository studentRepository;

    public StudentProfileService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getStudentProfile(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return mapToResponse(student);
    }

    @Transactional
    public StudentProfileResponse updateStudentProfile(
            String email,
            StudentProfileUpdateRequest request) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        applyUpdates(student, request);
        return mapToResponse(studentRepository.save(student));
    }

    public void applyUpdates(Student student, StudentProfileUpdateRequest request) {
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            student.setFullName(request.getFullName().trim());
        }
        if (request.getMobileNumber() != null && !request.getMobileNumber().isBlank()) {
            student.setMobileNumber(request.getMobileNumber().trim());
        }
        if (request.getDateOfBirth() != null) {
            student.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getGender() != null) {
            student.setGender(request.getGender().trim());
        }
        if (request.getCity() != null) {
            student.setCity(request.getCity().trim());
        }
        if (request.getDegree() != null) {
            student.setDegree(request.getDegree().trim());
        }
        if (request.getDepartment() != null) {
            student.setDepartment(request.getDepartment().trim());
        }
        if (request.getAdmissionYear() != null) {
            student.setAdmissionYear(request.getAdmissionYear());
        }
        if (request.getGraduationYear() != null) {
            student.setGraduationYear(request.getGraduationYear());
        }
        if (request.getCurrentSemester() != null) {
            student.setCurrentSemester(request.getCurrentSemester());
        }
        if (request.getTenthPercentage() != null) {
            student.setTenthPercentage(request.getTenthPercentage());
        }
        if (request.getTenthBoard() != null) {
            student.setTenthBoard(request.getTenthBoard().trim());
        }
        if (request.getTwelfthPercentage() != null) {
            student.setTwelfthPercentage(request.getTwelfthPercentage());
        }
        if (request.getTwelfthBoard() != null) {
            student.setTwelfthBoard(request.getTwelfthBoard().trim());
        }
        if (request.getCgpa() != null) {
            student.setCgpa(request.getCgpa());
        }
        if (request.getActiveBacklogs() != null) {
            student.setActiveBacklogs(request.getActiveBacklogs());
        }
        if (request.getArrearHistory() != null) {
            student.setArrearHistory(request.getArrearHistory());
        }
        if (request.getEducationGapYears() != null) {
            student.setEducationGapYears(request.getEducationGapYears());
        }
        if (request.getLinkedInUrl() != null) {
            student.setLinkedInUrl(blankToNull(request.getLinkedInUrl()));
        }
        if (request.getGithubUrl() != null) {
            student.setGithubUrl(blankToNull(request.getGithubUrl()));
        }
        if (request.getSkills() != null) {
            student.setSkills(blankToNull(request.getSkills()));
        }
        if (request.getCertifications() != null) {
            student.setCertifications(blankToNull(request.getCertifications()));
        }
    }

    public int calculateCompletion(Student s) {
        int filled = 0;
        int total = 16;
        if (isPresent(s.getFullName())) filled++;
        if (isPresent(s.getMobileNumber())) filled++;
        if (s.getDateOfBirth() != null) filled++;
        if (isPresent(s.getGender())) filled++;
        if (isPresent(s.getCity())) filled++;
        if (isPresent(s.getDegree())) filled++;
        if (isPresent(s.getDepartment())) filled++;
        if (s.getGraduationYear() != null) filled++;
        if (s.getTenthPercentage() != null) filled++;
        if (s.getTwelfthPercentage() != null) filled++;
        if (s.getCgpa() != null) filled++;
        if (s.getActiveBacklogs() != null) filled++;
        if (isPresent(s.getLinkedInUrl())) filled++;
        if (isPresent(s.getGithubUrl())) filled++;
        if (isPresent(s.getSkills())) filled++;
        if (isPresent(s.getResumePath())) filled++;
        return Math.round((filled * 100.0f) / total);
    }

    public StudentProfileResponse mapToResponse(Student student) {
        StudentProfileResponse response = new StudentProfileResponse();
        response.setId(student.getId());
        response.setFullName(student.getFullName());
        response.setRegisterNumber(student.getRegisterNumber());
        response.setEmail(student.getEmail());
        response.setMobileNumber(student.getMobileNumber());
        response.setDateOfBirth(student.getDateOfBirth());
        response.setGender(student.getGender());
        response.setCity(student.getCity());
        response.setCollegeName(student.getCollegeName());
        response.setDegree(student.getDegree());
        response.setDepartment(student.getDepartment());
        response.setAdmissionYear(student.getAdmissionYear());
        response.setGraduationYear(student.getGraduationYear());
        response.setCurrentSemester(student.getCurrentSemester());
        response.setTenthPercentage(student.getTenthPercentage());
        response.setTenthBoard(student.getTenthBoard());
        response.setTwelfthPercentage(student.getTwelfthPercentage());
        response.setTwelfthBoard(student.getTwelfthBoard());
        response.setCgpa(student.getCgpa());
        response.setActiveBacklogs(student.getActiveBacklogs());
        response.setArrearHistory(student.getArrearHistory());
        response.setEducationGapYears(student.getEducationGapYears());
        response.setLinkedInUrl(student.getLinkedInUrl());
        response.setGithubUrl(student.getGithubUrl());
        response.setSkills(student.getSkills());
        response.setCertifications(student.getCertifications());
        response.setResumeFileName(student.getResumeFileName());
        response.setResumeUploadedAt(student.getResumeUploadedAt());
        response.setActive(Boolean.TRUE.equals(student.getActive()));
        response.setProfileCompletion(calculateCompletion(student));
        response.setCreatedAt(student.getCreatedAt());
        return response;
    }

    private boolean isPresent(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String blankToNull(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}

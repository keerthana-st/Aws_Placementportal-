package com.placementportal.service;

import com.placementportal.dto.request.StudentProfileUpdateRequest;
import com.placementportal.dto.response.StudentProfileResponse;
import com.placementportal.entity.ApplicationStatus;
import com.placementportal.entity.RecipientType;
import com.placementportal.entity.Student;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.ApplicationRepository;
import com.placementportal.repository.NotificationRepository;
import com.placementportal.repository.ResumeRepository;
import com.placementportal.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminStudentService {

    private final StudentRepository studentRepository;
    private final StudentProfileService studentProfileService;
    private final ApplicationRepository applicationRepository;
    private final ResumeRepository resumeRepository;
    private final NotificationRepository notificationRepository;

    public AdminStudentService(
            StudentRepository studentRepository,
            StudentProfileService studentProfileService,
            ApplicationRepository applicationRepository,
            ResumeRepository resumeRepository,
            NotificationRepository notificationRepository) {
        this.studentRepository = studentRepository;
        this.studentProfileService = studentProfileService;
        this.applicationRepository = applicationRepository;
        this.resumeRepository = resumeRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getStudents(String search, String department, Boolean active) {
        String normalizedSearch = (search == null || search.trim().isEmpty()) ? null : search.trim();
        String normalizedDept = (department == null || department.trim().isEmpty()) ? null : department.trim();
        return studentRepository.searchStudents(normalizedSearch, normalizedDept, active)
                .stream()
                .map(studentProfileService::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return studentProfileService.mapToResponse(student);
    }

    @Transactional
    public StudentProfileResponse updateStudent(Long id, StudentProfileUpdateRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        studentProfileService.applyUpdates(student, request);
        return studentProfileService.mapToResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentProfileResponse setStudentStatus(Long id, boolean active) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        student.setActive(active);
        return studentProfileService.mapToResponse(studentRepository.save(student));
    }

    @Transactional
    public void deleteStudent(Long id, boolean force) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        if (!force && applicationRepository.existsByStudentIdAndStatus(id, ApplicationStatus.SELECTED)) {
            throw new IllegalStateException(
                    "Cannot delete a student who has been SELECTED for a job. Deactivate the account instead or use force=true."
            );
        }

        applicationRepository.deleteByStudentId(id);
        resumeRepository.deleteByStudentId(id);
        notificationRepository.deleteByRecipientTypeAndRecipientId(RecipientType.STUDENT, id);
        studentRepository.delete(student);
    }
}

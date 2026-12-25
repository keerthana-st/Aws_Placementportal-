package com.placementportal.service;

import com.placementportal.dto.request.ApplicationCreateRequest;
import com.placementportal.dto.request.ApplicationStatusUpdateRequest;
import com.placementportal.dto.response.ApplicationResponse;
import com.placementportal.entity.*;
import com.placementportal.exception.DuplicateResourceException;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.ApplicationRepository;
import com.placementportal.repository.JobRepository;
import com.placementportal.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final EligibilityService eligibilityService;
    private final NotificationService notificationService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            StudentRepository studentRepository,
            JobRepository jobRepository,
            EligibilityService eligibilityService,
            NotificationService notificationService) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
        this.eligibilityService = eligibilityService;
        this.notificationService = notificationService;
    }

    @Transactional
    public ApplicationResponse applyForJob(String studentEmail, ApplicationCreateRequest request) {
        Student student = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (!Boolean.TRUE.equals(student.getActive())) {
            throw new IllegalStateException("Your account is deactivated and cannot apply for jobs.");
        }

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + request.getJobId()));

        if (applicationRepository.existsByStudentIdAndJobId(student.getId(), job.getId())) {
            throw new DuplicateResourceException("You have already applied for this job.");
        }

        List<String> reasons = eligibilityService.checkEligibility(student, job);
        if (!reasons.isEmpty()) {
            throw new IllegalArgumentException("Not eligible: " + String.join(" ", reasons));
        }

        Application app = new Application();
        app.setStudent(student);
        app.setJob(job);
        app.setStatus(ApplicationStatus.APPLIED);
        app.setResumeSnapshotName(student.getResumeFileName());
        app.setResumeSnapshotPath(student.getResumePath());
        app.setCoverNote(request.getCoverNote() != null ? request.getCoverNote().trim() : null);

        Application saved = applicationRepository.save(app);

        notificationService.notifyStudent(
                student.getId(),
                "Application Submitted: " + job.getTitle(),
                "Your application for " + job.getTitle() + " at " + job.getCompany().getName()
                        + " has been submitted successfully.",
                NotificationType.APPLICATION
        );

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getStudentApplications(String studentEmail) {
        Student student = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public void withdrawApplication(String studentEmail, Long applicationId) {
        Student student = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Application app = applicationRepository.findByIdAndStudentId(applicationId, student.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        if (app.getStatus() != ApplicationStatus.APPLIED) {
            throw new IllegalStateException("Only applications with status APPLIED can be withdrawn.");
        }
        app.setStatus(ApplicationStatus.WITHDRAWN);
        applicationRepository.save(app);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> filterApplications(
            Long companyId,
            Long jobId,
            ApplicationStatus status,
            String search) {
        String normalizedSearch = (search == null || search.trim().isEmpty()) ? null : search.trim();
        return applicationRepository.filterApplications(companyId, jobId, status, normalizedSearch)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(Long id) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));
        return mapToResponse(app);
    }

    @Transactional
    public ApplicationResponse updateApplicationStatus(Long id, ApplicationStatusUpdateRequest request) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));

        app.setStatus(request.getStatus());
        if (request.getAdminRemarks() != null) {
            app.setAdminRemarks(request.getAdminRemarks().trim());
        }
        Application updated = applicationRepository.save(app);

        String remarksSuffix = (updated.getAdminRemarks() != null && !updated.getAdminRemarks().isBlank())
                ? " Remarks: " + updated.getAdminRemarks()
                : "";

        notificationService.notifyStudent(
                updated.getStudent().getId(),
                "Application Update: " + updated.getJob().getTitle(),
                "Your application status at " + updated.getJob().getCompany().getName()
                        + " is now " + updated.getStatus().name().replace('_', ' ') + "." + remarksSuffix,
                NotificationType.APPLICATION
        );

        return mapToResponse(updated);
    }

    public ApplicationResponse mapToResponse(Application a) {
        ApplicationResponse r = new ApplicationResponse();
        r.setId(a.getId());
        r.setStudentId(a.getStudent().getId());
        r.setStudentName(a.getStudent().getFullName());
        r.setStudentEmail(a.getStudent().getEmail());
        r.setRegisterNumber(a.getStudent().getRegisterNumber());
        r.setDepartment(a.getStudent().getDepartment());
        r.setStudentCgpa(a.getStudent().getCgpa());
        r.setGraduationYear(a.getStudent().getGraduationYear());
        r.setJobId(a.getJob().getId());
        r.setJobTitle(a.getJob().getTitle());
        r.setCompanyId(a.getJob().getCompany().getId());
        r.setCompanyName(a.getJob().getCompany().getName());
        r.setPackageLpa(a.getJob().getPackageLpa());
        r.setStatus(a.getStatus());
        r.setResumeSnapshotName(a.getResumeSnapshotName() != null
                ? a.getResumeSnapshotName()
                : a.getStudent().getResumeFileName());
        String effectivePath = a.getResumeSnapshotPath() != null
                ? a.getResumeSnapshotPath()
                : a.getStudent().getResumePath();
        r.setHasResume(effectivePath != null && !effectivePath.isBlank());
        r.setCoverNote(a.getCoverNote());
        r.setAdminRemarks(a.getAdminRemarks());
        r.setAppliedAt(a.getAppliedAt());
        r.setUpdatedAt(a.getUpdatedAt());
        return r;
    }
}

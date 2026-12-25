package com.placementportal.controller;

import com.placementportal.dto.request.ApplicationCreateRequest;
import com.placementportal.dto.response.*;
import com.placementportal.entity.Student;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.StudentRepository;
import com.placementportal.service.*;

import jakarta.validation.Valid;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentPortalController {

    private final DashboardService dashboardService;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final ResumeStorageService resumeStorageService;
    private final NotificationService notificationService;
    private final StudentRepository studentRepository;

    public StudentPortalController(
            DashboardService dashboardService,
            JobService jobService,
            ApplicationService applicationService,
            ResumeStorageService resumeStorageService,
            NotificationService notificationService,
            StudentRepository studentRepository) {
        this.dashboardService = dashboardService;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.resumeStorageService = resumeStorageService;
        this.notificationService = notificationService;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<StudentDashboardResponse> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(dashboardService.getStudentDashboard(authentication.getName()));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponse>> getJobs(Authentication authentication) {
        return ResponseEntity.ok(jobService.getJobsForStudent(authentication.getName()));
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<JobResponse> getJobDetails(
            Authentication authentication,
            @PathVariable Long jobId) {
        return ResponseEntity.ok(jobService.getJobForStudent(jobId, authentication.getName()));
    }

    @PostMapping("/applications")
    public ResponseEntity<ApplicationResponse> applyForJob(
            Authentication authentication,
            @Valid @RequestBody ApplicationCreateRequest request) {
        ApplicationResponse response = applicationService.applyForJob(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(Authentication authentication) {
        return ResponseEntity.ok(applicationService.getStudentApplications(authentication.getName()));
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<Map<String, String>> withdrawApplication(
            Authentication authentication,
            @PathVariable Long id) {
        applicationService.withdrawApplication(authentication.getName(), id);
        return ResponseEntity.ok(Map.of("message", "Application withdrawn successfully"));
    }

    @PostMapping(value = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeResponse> uploadResume(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) {
        ResumeResponse response = resumeStorageService.uploadResume(authentication.getName(), file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/resume")
    public ResponseEntity<ResumeResponse> getResumeMetadata(Authentication authentication) {
        return ResponseEntity.ok(resumeStorageService.getActiveResumeMetadata(authentication.getName()));
    }

    @GetMapping("/resume/download")
    public ResponseEntity<Resource> downloadResume(Authentication authentication) {
        ResumeStorageService.DownloadedResume file =
                resumeStorageService.loadResumeByStudentEmail(authentication.getName());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.fileName().replace("\"", "") + "\"")
                .body(file.resource());
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationResponse>> getNotifications(Authentication authentication) {
        Long studentId = getStudentId(authentication.getName());
        return ResponseEntity.ok(notificationService.getStudentNotifications(studentId));
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<NotificationResponse> markRead(
            Authentication authentication,
            @PathVariable Long id) {
        Long studentId = getStudentId(authentication.getName());
        return ResponseEntity.ok(notificationService.markAsRead(id, studentId));
    }

    @PatchMapping("/notifications/read-all")
    public ResponseEntity<Map<String, String>> markAllRead(Authentication authentication) {
        Long studentId = getStudentId(authentication.getName());
        notificationService.markAllAsRead(studentId);
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
    }

    private Long getStudentId(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return student.getId();
    }
}

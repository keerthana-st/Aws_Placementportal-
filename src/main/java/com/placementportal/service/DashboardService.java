package com.placementportal.service;

import com.placementportal.dto.response.AdminDashboardResponse;
import com.placementportal.dto.response.StudentDashboardResponse;
import com.placementportal.entity.*;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationRepository notificationRepository;
    private final StudentProfileService studentProfileService;
    private final EligibilityService eligibilityService;
    private final ApplicationService applicationService;

    public DashboardService(
            StudentRepository studentRepository,
            CompanyRepository companyRepository,
            PlacementDriveRepository driveRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            NotificationRepository notificationRepository,
            StudentProfileService studentProfileService,
            EligibilityService eligibilityService,
            ApplicationService applicationService) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.notificationRepository = notificationRepository;
        this.studentProfileService = studentProfileService;
        this.eligibilityService = eligibilityService;
        this.applicationService = applicationService;
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getStudentDashboard(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        List<Job> activeJobs = jobRepository.findByActiveTrueOrderByCreatedAtDesc();
        long eligibleCount = activeJobs.stream()
                .filter(j -> eligibilityService.isEligible(student, j))
                .count();

        List<Application> myApps = applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId());
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            byStatus.put(s.name(), 0L);
        }
        for (Application a : myApps) {
            byStatus.merge(a.getStatus().name(), 1L, Long::sum);
        }

        long unread = notificationRepository
                .findForStudent(RecipientType.ALL_STUDENTS, RecipientType.STUDENT, student.getId())
                .stream()
                .filter(n -> !Boolean.TRUE.equals(n.getIsRead()))
                .count();

        StudentDashboardResponse resp = new StudentDashboardResponse();
        resp.setFullName(student.getFullName());
        resp.setDepartment(student.getDepartment());
        resp.setProfileCompletion(studentProfileService.calculateCompletion(student));
        resp.setHasResume(student.getResumePath() != null && !student.getResumePath().isBlank());
        resp.setAvailableJobs(activeJobs.size());
        resp.setEligibleJobs(eligibleCount);
        resp.setAppliedJobs(myApps.size());
        resp.setShortlistedJobs(byStatus.getOrDefault(ApplicationStatus.SHORTLISTED.name(), 0L));
        resp.setSelectedJobs(byStatus.getOrDefault(ApplicationStatus.SELECTED.name(), 0L));
        resp.setUnreadNotifications(unread);
        resp.setApplicationsByStatus(byStatus);
        resp.setRecentApplications(myApps.stream().limit(5).map(applicationService::mapToResponse).toList());
        return resp;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboard() {
        long totalStudents = studentRepository.count();
        long activeStudents = studentRepository.countByActiveTrue();
        long inactiveStudents = studentRepository.countByActiveFalse();
        long placedStudents = applicationRepository.countDistinctStudentsByStatus(ApplicationStatus.SELECTED);

        double placementRate = totalStudents > 0
                ? Math.round((placedStudents * 10000.0) / totalStudents) / 100.0
                : 0.0;

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            byStatus.put(s.name(), applicationRepository.countByStatus(s));
        }

        Map<String, Long> byDept = new LinkedHashMap<>();
        for (Student s : studentRepository.findAll()) {
            String dept = (s.getDepartment() == null || s.getDepartment().isBlank())
                    ? "Unspecified"
                    : s.getDepartment().trim();
            byDept.merge(dept, 1L, Long::sum);
        }

        AdminDashboardResponse resp = new AdminDashboardResponse();
        resp.setTotalStudents(totalStudents);
        resp.setActiveStudents(activeStudents);
        resp.setInactiveStudents(inactiveStudents);
        resp.setTotalCompanies(companyRepository.count());
        resp.setActiveCompanies(companyRepository.countByActiveTrue());
        resp.setTotalDrives(driveRepository.count());
        resp.setTotalJobs(jobRepository.count());
        resp.setActiveJobs(jobRepository.countByActiveTrue());
        resp.setTotalApplications(applicationRepository.count());
        resp.setShortlistedApplications(byStatus.getOrDefault(ApplicationStatus.SHORTLISTED.name(), 0L));
        resp.setInterviewScheduledApplications(byStatus.getOrDefault(ApplicationStatus.INTERVIEW_SCHEDULED.name(), 0L));
        resp.setSelectedApplications(byStatus.getOrDefault(ApplicationStatus.SELECTED.name(), 0L));
        resp.setRejectedApplications(byStatus.getOrDefault(ApplicationStatus.REJECTED.name(), 0L));
        resp.setPlacedStudents(placedStudents);
        resp.setPlacementRate(placementRate);
        resp.setApplicationsByStatus(byStatus);
        resp.setStudentsByDepartment(byDept);
        resp.setRecentApplications(applicationRepository.findTop10ByOrderByAppliedAtDesc()
                .stream()
                .map(applicationService::mapToResponse)
                .toList());
        return resp;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getPublicStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("companies", companyRepository.countByActiveTrue());
        stats.put("activeJobs", jobRepository.countByActiveTrue());
        stats.put("students", studentRepository.countByActiveTrue());
        stats.put("placements", applicationRepository.countDistinctStudentsByStatus(ApplicationStatus.SELECTED));
        return stats;
    }
}

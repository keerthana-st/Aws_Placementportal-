package com.placementportal.service;

import com.placementportal.dto.request.JobRequest;
import com.placementportal.dto.response.JobResponse;
import com.placementportal.entity.*;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.ApplicationRepository;
import com.placementportal.repository.CompanyRepository;
import com.placementportal.repository.JobRepository;
import com.placementportal.repository.PlacementDriveRepository;
import com.placementportal.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final EligibilityService eligibilityService;
    private final NotificationService notificationService;

    public JobService(
            JobRepository jobRepository,
            CompanyRepository companyRepository,
            PlacementDriveRepository driveRepository,
            ApplicationRepository applicationRepository,
            StudentRepository studentRepository,
            EligibilityService eligibilityService,
            NotificationService notificationService) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.eligibilityService = eligibilityService;
        this.notificationService = notificationService;
    }

    @Transactional
    public JobResponse createJob(JobRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + request.getCompanyId()));

        PlacementDrive drive = null;
        if (request.getDriveId() != null) {
            drive = driveRepository.findById(request.getDriveId())
                    .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + request.getDriveId()));
        }

        Job job = new Job();
        job.setCompany(company);
        job.setPlacementDrive(drive);
        applyRequest(job, request);
        Job saved = jobRepository.save(job);

        if (Boolean.TRUE.equals(saved.getActive())) {
            notificationService.notifyAllStudents(
                    "New Job: " + saved.getTitle() + " at " + company.getName(),
                    "A new " + saved.getJobType().name().replace('_', ' ')
                            + " opportunity is open at " + company.getName()
                            + (saved.getDeadline() != null ? ". Apply before " + saved.getDeadline() + "." : "."),
                    NotificationType.JOB
            );
        }

        return mapToResponse(saved, null);
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs(boolean activeOnly) {
        List<Job> list = activeOnly
                ? jobRepository.findByActiveTrueOrderByCreatedAtDesc()
                : jobRepository.findAllByOrderByCreatedAtDesc();
        return list.stream().map(j -> mapToResponse(j, null)).toList();
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getJobsForStudent(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return jobRepository.findByActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(j -> mapToResponse(j, student))
                .toList();
    }

    @Transactional(readOnly = true)
    public JobResponse getJobForStudent(Long jobId, String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + jobId));
        return mapToResponse(job, student);
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + id));
        return mapToResponse(job, null);
    }

    @Transactional
    public JobResponse updateJob(Long id, JobRequest request) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + id));
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + request.getCompanyId()));

        PlacementDrive drive = null;
        if (request.getDriveId() != null) {
            drive = driveRepository.findById(request.getDriveId())
                    .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + request.getDriveId()));
        }

        job.setCompany(company);
        job.setPlacementDrive(drive);
        applyRequest(job, request);
        return mapToResponse(jobRepository.save(job), null);
    }

    @Transactional
    public JobResponse setJobStatus(Long id, boolean active) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + id));
        job.setActive(active);
        return mapToResponse(jobRepository.save(job), null);
    }

    @Transactional
    public void deleteJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + id));
        long appCount = applicationRepository.countByJobId(id);
        if (appCount > 0) {
            throw new IllegalStateException(
                    "Cannot delete job with " + appCount + " application(s). Close it instead."
            );
        }
        jobRepository.delete(job);
    }

    private void applyRequest(Job j, JobRequest r) {
        j.setTitle(r.getTitle().trim());
        j.setDescription(trimToNull(r.getDescription()));
        j.setLocation(trimToNull(r.getLocation()));
        j.setJobType(r.getJobType() != null ? r.getJobType() : JobType.FULL_TIME);
        j.setPackageLpa(r.getPackageLpa());
        j.setMinCgpa(r.getMinCgpa());
        j.setMinTenthPercentage(r.getMinTenthPercentage());
        j.setMinTwelfthPercentage(r.getMinTwelfthPercentage());
        j.setMaxActiveBacklogs(r.getMaxActiveBacklogs());
        j.setEligibleDepartments(trimToNull(r.getEligibleDepartments()));
        j.setGraduationYear(r.getGraduationYear());
        j.setRequiredSkills(trimToNull(r.getRequiredSkills()));
        j.setDeadline(r.getDeadline());
        j.setOpenings(r.getOpenings());
        if (r.getActive() != null) j.setActive(r.getActive());
    }

    public JobResponse mapToResponse(Job j, Student studentContext) {
        JobResponse r = new JobResponse();
        r.setId(j.getId());
        r.setCompanyId(j.getCompany().getId());
        r.setCompanyName(j.getCompany().getName());
        r.setCompanyLocation(j.getCompany().getLocation());
        r.setCompanyIndustry(j.getCompany().getIndustry());
        if (j.getPlacementDrive() != null) {
            r.setDriveId(j.getPlacementDrive().getId());
            r.setDriveTitle(j.getPlacementDrive().getTitle());
        }
        r.setTitle(j.getTitle());
        r.setDescription(j.getDescription());
        r.setLocation(j.getLocation());
        r.setJobType(j.getJobType());
        r.setPackageLpa(j.getPackageLpa());
        r.setMinCgpa(j.getMinCgpa());
        r.setMinTenthPercentage(j.getMinTenthPercentage());
        r.setMinTwelfthPercentage(j.getMinTwelfthPercentage());
        r.setMaxActiveBacklogs(j.getMaxActiveBacklogs());
        r.setEligibleDepartments(j.getEligibleDepartments());
        r.setGraduationYear(j.getGraduationYear());
        r.setRequiredSkills(j.getRequiredSkills());
        r.setDeadline(j.getDeadline());
        r.setOpenings(j.getOpenings());
        r.setActive(Boolean.TRUE.equals(j.getActive()));
        r.setApplicationCount(applicationRepository.countByJobId(j.getId()));
        r.setCreatedAt(j.getCreatedAt());

        if (studentContext != null) {
            List<String> reasons = eligibilityService.checkEligibility(studentContext, j);
            r.setEligibilityReasons(reasons);
            r.setEligible(reasons.isEmpty());
            r.setAlreadyApplied(applicationRepository.existsByStudentIdAndJobId(studentContext.getId(), j.getId()));
        }
        return r;
    }

    private String trimToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}

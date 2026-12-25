package com.placementportal.controller;

import com.placementportal.dto.request.ApplicationStatusUpdateRequest;
import com.placementportal.dto.response.ApplicationResponse;
import com.placementportal.entity.ApplicationStatus;
import com.placementportal.service.ApplicationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/admin/applications")
public class AdminApplicationController {

    private final ApplicationService applicationService;

    public AdminApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> listApplications(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(applicationService.filterApplications(companyId, jobId, status, search));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportApplicationsCsv(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search) {
        List<ApplicationResponse> apps = applicationService.filterApplications(companyId, jobId, status, search);
        StringBuilder sb = new StringBuilder();
        sb.append("Application ID,Student Name,Register Number,Email,Department,CGPA,Company,Job Title,Package LPA,Status,Admin Remarks,Applied At\n");
        for (ApplicationResponse a : apps) {
            sb.append(csv(a.getId())).append(',')
              .append(csv(a.getStudentName())).append(',')
              .append(csv(a.getRegisterNumber())).append(',')
              .append(csv(a.getStudentEmail())).append(',')
              .append(csv(a.getDepartment())).append(',')
              .append(csv(a.getStudentCgpa())).append(',')
              .append(csv(a.getCompanyName())).append(',')
              .append(csv(a.getJobTitle())).append(',')
              .append(csv(a.getPackageLpa())).append(',')
              .append(csv(a.getStatus())).append(',')
              .append(csv(a.getAdminRemarks())).append(',')
              .append(csv(a.getAppliedAt())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"applications.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplication(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        return ResponseEntity.ok(applicationService.updateApplicationStatus(id, request));
    }

    private String csv(Object value) {
        if (value == null) return "";
        String s = String.valueOf(value).replace("\r", " ").replace("\n", " ");
        if (!s.isEmpty() && "=+-@\t".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}

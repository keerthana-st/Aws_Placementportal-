package com.placementportal.controller;

import com.placementportal.dto.response.CompanyResponse;
import com.placementportal.dto.response.JobResponse;
import com.placementportal.dto.response.PlacementDriveResponse;
import com.placementportal.service.CompanyService;
import com.placementportal.service.JobService;
import com.placementportal.service.PlacementDriveService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CompanyService companyService;
    private final PlacementDriveService driveService;
    private final JobService jobService;

    public CatalogController(
            CompanyService companyService,
            PlacementDriveService driveService,
            JobService jobService) {
        this.companyService = companyService;
        this.driveService = driveService;
        this.jobService = jobService;
    }

    @GetMapping("/companies")
    public ResponseEntity<List<CompanyResponse>> getCompanies() {
        return ResponseEntity.ok(companyService.getAllCompanies(true));
    }

    @GetMapping("/companies/{id}")
    public ResponseEntity<CompanyResponse> getCompany(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.getCompanyById(id));
    }

    @GetMapping("/drives")
    public ResponseEntity<List<PlacementDriveResponse>> getDrives() {
        return ResponseEntity.ok(driveService.getAllDrives());
    }

    @GetMapping("/drives/{id}")
    public ResponseEntity<PlacementDriveResponse> getDrive(@PathVariable Long id) {
        return ResponseEntity.ok(driveService.getDriveById(id));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponse>> getJobs() {
        return ResponseEntity.ok(jobService.getAllJobs(true));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }
}

package com.placementportal.service;

import com.placementportal.dto.request.PlacementDriveRequest;
import com.placementportal.dto.response.PlacementDriveResponse;
import com.placementportal.entity.DriveStatus;
import com.placementportal.entity.PlacementDrive;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.JobRepository;
import com.placementportal.repository.PlacementDriveRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlacementDriveService {

    private final PlacementDriveRepository driveRepository;
    private final JobRepository jobRepository;

    public PlacementDriveService(
            PlacementDriveRepository driveRepository,
            JobRepository jobRepository) {
        this.driveRepository = driveRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public PlacementDriveResponse createDrive(PlacementDriveRequest request) {
        PlacementDrive drive = new PlacementDrive();
        applyRequest(drive, request);
        return mapToResponse(driveRepository.save(drive));
    }

    @Transactional(readOnly = true)
    public List<PlacementDriveResponse> getAllDrives() {
        return driveRepository.findAllByOrderByDriveDateDescCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PlacementDriveResponse getDriveById(Long id) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + id));
        return mapToResponse(drive);
    }

    @Transactional
    public PlacementDriveResponse updateDrive(Long id, PlacementDriveRequest request) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + id));
        applyRequest(drive, request);
        return mapToResponse(driveRepository.save(drive));
    }

    @Transactional
    public void deleteDrive(Long id) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with ID: " + id));
        long jobCount = jobRepository.countByPlacementDriveId(id);
        if (jobCount > 0) {
            throw new IllegalStateException(
                    "Cannot delete placement drive linked to " + jobCount + " job(s)."
            );
        }
        driveRepository.delete(drive);
    }

    private void applyRequest(PlacementDrive d, PlacementDriveRequest r) {
        d.setTitle(r.getTitle().trim());
        d.setDescription(trimToNull(r.getDescription()));
        d.setAcademicYear(trimToNull(r.getAcademicYear()));
        d.setDriveDate(r.getDriveDate());
        d.setVenue(trimToNull(r.getVenue()));
        d.setStatus(r.getStatus() != null ? r.getStatus() : DriveStatus.UPCOMING);
    }

    public PlacementDriveResponse mapToResponse(PlacementDrive d) {
        PlacementDriveResponse r = new PlacementDriveResponse();
        r.setId(d.getId());
        r.setTitle(d.getTitle());
        r.setDescription(d.getDescription());
        r.setAcademicYear(d.getAcademicYear());
        r.setDriveDate(d.getDriveDate());
        r.setVenue(d.getVenue());
        r.setStatus(d.getStatus());
        r.setJobCount(jobRepository.countByPlacementDriveId(d.getId()));
        r.setCreatedAt(d.getCreatedAt());
        return r;
    }

    private String trimToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }
}

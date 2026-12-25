package com.placementportal.controller;

import com.placementportal.dto.request.PlacementDriveRequest;
import com.placementportal.dto.response.PlacementDriveResponse;
import com.placementportal.service.PlacementDriveService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/drives")
public class AdminDriveController {

    private final PlacementDriveService driveService;

    public AdminDriveController(PlacementDriveService driveService) {
        this.driveService = driveService;
    }

    @PostMapping
    public ResponseEntity<PlacementDriveResponse> createDrive(@Valid @RequestBody PlacementDriveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(driveService.createDrive(request));
    }

    @GetMapping
    public ResponseEntity<List<PlacementDriveResponse>> listDrives() {
        return ResponseEntity.ok(driveService.getAllDrives());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlacementDriveResponse> getDrive(@PathVariable Long id) {
        return ResponseEntity.ok(driveService.getDriveById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlacementDriveResponse> updateDrive(
            @PathVariable Long id,
            @Valid @RequestBody PlacementDriveRequest request) {
        return ResponseEntity.ok(driveService.updateDrive(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteDrive(@PathVariable Long id) {
        driveService.deleteDrive(id);
        return ResponseEntity.ok(Map.of("message", "Placement drive deleted successfully"));
    }
}

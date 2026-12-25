package com.placementportal.dto.request;

import com.placementportal.entity.DriveStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class PlacementDriveRequest {

    @NotBlank(message = "Drive title is required")
    @Size(max = 150)
    private String title;

    private String description;

    @Size(max = 20)
    private String academicYear;

    private LocalDate driveDate;

    @Size(max = 150)
    private String venue;

    private DriveStatus status = DriveStatus.UPCOMING;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public DriveStatus getStatus() { return status; }
    public void setStatus(DriveStatus status) { this.status = status; }
}

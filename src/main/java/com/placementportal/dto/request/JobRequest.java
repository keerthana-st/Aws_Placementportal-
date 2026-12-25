package com.placementportal.dto.request;

import com.placementportal.entity.JobType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class JobRequest {

    @NotNull(message = "Company ID is required")
    private Long companyId;

    private Long driveId;

    @NotBlank(message = "Job title is required")
    @Size(max = 150)
    private String title;

    private String description;

    @Size(max = 150)
    private String location;

    private JobType jobType = JobType.FULL_TIME;

    @DecimalMin(value = "0.0", message = "Package cannot be negative")
    private BigDecimal packageLpa;

    @DecimalMin(value = "0.0", message = "Minimum CGPA cannot be negative")
    @DecimalMax(value = "10.0", message = "Minimum CGPA cannot exceed 10")
    private BigDecimal minCgpa;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    private BigDecimal minTenthPercentage;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    private BigDecimal minTwelfthPercentage;

    @Min(value = 0)
    private Integer maxActiveBacklogs;

    @Size(max = 255)
    private String eligibleDepartments;

    @Min(value = 2000)
    @Max(value = 2100)
    private Integer graduationYear;

    @Size(max = 500)
    private String requiredSkills;

    private LocalDate deadline;

    @Min(value = 1, message = "Openings must be at least 1")
    private Integer openings;

    private Boolean active = true;

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public JobType getJobType() { return jobType; }
    public void setJobType(JobType jobType) { this.jobType = jobType; }

    public BigDecimal getPackageLpa() { return packageLpa; }
    public void setPackageLpa(BigDecimal packageLpa) { this.packageLpa = packageLpa; }

    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }

    public BigDecimal getMinTenthPercentage() { return minTenthPercentage; }
    public void setMinTenthPercentage(BigDecimal minTenthPercentage) { this.minTenthPercentage = minTenthPercentage; }

    public BigDecimal getMinTwelfthPercentage() { return minTwelfthPercentage; }
    public void setMinTwelfthPercentage(BigDecimal minTwelfthPercentage) { this.minTwelfthPercentage = minTwelfthPercentage; }

    public Integer getMaxActiveBacklogs() { return maxActiveBacklogs; }
    public void setMaxActiveBacklogs(Integer maxActiveBacklogs) { this.maxActiveBacklogs = maxActiveBacklogs; }

    public String getEligibleDepartments() { return eligibleDepartments; }
    public void setEligibleDepartments(String eligibleDepartments) { this.eligibleDepartments = eligibleDepartments; }

    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }

    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public Integer getOpenings() { return openings; }
    public void setOpenings(Integer openings) { this.openings = openings; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}

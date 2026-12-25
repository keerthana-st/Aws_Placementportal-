package com.placementportal.dto.response;

import com.placementportal.entity.JobType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class JobResponse {

    private Long id;
    private Long companyId;
    private String companyName;
    private String companyLocation;
    private String companyIndustry;
    private Long driveId;
    private String driveTitle;
    private String title;
    private String description;
    private String location;
    private JobType jobType;
    private BigDecimal packageLpa;
    private BigDecimal minCgpa;
    private BigDecimal minTenthPercentage;
    private BigDecimal minTwelfthPercentage;
    private Integer maxActiveBacklogs;
    private String eligibleDepartments;
    private Integer graduationYear;
    private String requiredSkills;
    private LocalDate deadline;
    private Integer openings;
    private Boolean active;
    private long applicationCount;
    private Boolean eligible;
    private List<String> eligibilityReasons;
    private Boolean alreadyApplied;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyLocation() { return companyLocation; }
    public void setCompanyLocation(String companyLocation) { this.companyLocation = companyLocation; }

    public String getCompanyIndustry() { return companyIndustry; }
    public void setCompanyIndustry(String companyIndustry) { this.companyIndustry = companyIndustry; }

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }

    public String getDriveTitle() { return driveTitle; }
    public void setDriveTitle(String driveTitle) { this.driveTitle = driveTitle; }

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

    public long getApplicationCount() { return applicationCount; }
    public void setApplicationCount(long applicationCount) { this.applicationCount = applicationCount; }

    public Boolean getEligible() { return eligible; }
    public void setEligible(Boolean eligible) { this.eligible = eligible; }

    public List<String> getEligibilityReasons() { return eligibilityReasons; }
    public void setEligibilityReasons(List<String> eligibilityReasons) { this.eligibilityReasons = eligibilityReasons; }

    public Boolean getAlreadyApplied() { return alreadyApplied; }
    public void setAlreadyApplied(Boolean alreadyApplied) { this.alreadyApplied = alreadyApplied; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

package com.placementportal.dto.response;

import java.util.List;
import java.util.Map;

public class AdminDashboardResponse {

    private long totalStudents;
    private long activeStudents;
    private long inactiveStudents;
    private long totalCompanies;
    private long activeCompanies;
    private long totalDrives;
    private long totalJobs;
    private long activeJobs;
    private long totalApplications;
    private long shortlistedApplications;
    private long interviewScheduledApplications;
    private long selectedApplications;
    private long rejectedApplications;
    private long placedStudents;
    private double placementRate;
    private Map<String, Long> applicationsByStatus;
    private Map<String, Long> studentsByDepartment;
    private List<ApplicationResponse> recentApplications;

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getActiveStudents() { return activeStudents; }
    public void setActiveStudents(long activeStudents) { this.activeStudents = activeStudents; }

    public long getInactiveStudents() { return inactiveStudents; }
    public void setInactiveStudents(long inactiveStudents) { this.inactiveStudents = inactiveStudents; }

    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }

    public long getActiveCompanies() { return activeCompanies; }
    public void setActiveCompanies(long activeCompanies) { this.activeCompanies = activeCompanies; }

    public long getTotalDrives() { return totalDrives; }
    public void setTotalDrives(long totalDrives) { this.totalDrives = totalDrives; }

    public long getTotalJobs() { return totalJobs; }
    public void setTotalJobs(long totalJobs) { this.totalJobs = totalJobs; }

    public long getActiveJobs() { return activeJobs; }
    public void setActiveJobs(long activeJobs) { this.activeJobs = activeJobs; }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public long getShortlistedApplications() { return shortlistedApplications; }
    public void setShortlistedApplications(long shortlistedApplications) { this.shortlistedApplications = shortlistedApplications; }

    public long getInterviewScheduledApplications() { return interviewScheduledApplications; }
    public void setInterviewScheduledApplications(long interviewScheduledApplications) { this.interviewScheduledApplications = interviewScheduledApplications; }

    public long getSelectedApplications() { return selectedApplications; }
    public void setSelectedApplications(long selectedApplications) { this.selectedApplications = selectedApplications; }

    public long getRejectedApplications() { return rejectedApplications; }
    public void setRejectedApplications(long rejectedApplications) { this.rejectedApplications = rejectedApplications; }

    public long getPlacedStudents() { return placedStudents; }
    public void setPlacedStudents(long placedStudents) { this.placedStudents = placedStudents; }

    public double getPlacementRate() { return placementRate; }
    public void setPlacementRate(double placementRate) { this.placementRate = placementRate; }

    public Map<String, Long> getApplicationsByStatus() { return applicationsByStatus; }
    public void setApplicationsByStatus(Map<String, Long> applicationsByStatus) { this.applicationsByStatus = applicationsByStatus; }

    public Map<String, Long> getStudentsByDepartment() { return studentsByDepartment; }
    public void setStudentsByDepartment(Map<String, Long> studentsByDepartment) { this.studentsByDepartment = studentsByDepartment; }

    public List<ApplicationResponse> getRecentApplications() { return recentApplications; }
    public void setRecentApplications(List<ApplicationResponse> recentApplications) { this.recentApplications = recentApplications; }
}

package com.placementportal.dto.response;

import java.util.List;
import java.util.Map;

public class StudentDashboardResponse {

    private String fullName;
    private String department;
    private Integer profileCompletion;
    private boolean hasResume;
    private long availableJobs;
    private long eligibleJobs;
    private long appliedJobs;
    private long shortlistedJobs;
    private long selectedJobs;
    private long unreadNotifications;
    private Map<String, Long> applicationsByStatus;
    private List<ApplicationResponse> recentApplications;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getProfileCompletion() { return profileCompletion; }
    public void setProfileCompletion(Integer profileCompletion) { this.profileCompletion = profileCompletion; }

    public boolean isHasResume() { return hasResume; }
    public void setHasResume(boolean hasResume) { this.hasResume = hasResume; }

    public long getAvailableJobs() { return availableJobs; }
    public void setAvailableJobs(long availableJobs) { this.availableJobs = availableJobs; }

    public long getEligibleJobs() { return eligibleJobs; }
    public void setEligibleJobs(long eligibleJobs) { this.eligibleJobs = eligibleJobs; }

    public long getAppliedJobs() { return appliedJobs; }
    public void setAppliedJobs(long appliedJobs) { this.appliedJobs = appliedJobs; }

    public long getShortlistedJobs() { return shortlistedJobs; }
    public void setShortlistedJobs(long shortlistedJobs) { this.shortlistedJobs = shortlistedJobs; }

    public long getSelectedJobs() { return selectedJobs; }
    public void setSelectedJobs(long selectedJobs) { this.selectedJobs = selectedJobs; }

    public long getUnreadNotifications() { return unreadNotifications; }
    public void setUnreadNotifications(long unreadNotifications) { this.unreadNotifications = unreadNotifications; }

    public Map<String, Long> getApplicationsByStatus() { return applicationsByStatus; }
    public void setApplicationsByStatus(Map<String, Long> applicationsByStatus) { this.applicationsByStatus = applicationsByStatus; }

    public List<ApplicationResponse> getRecentApplications() { return recentApplications; }
    public void setRecentApplications(List<ApplicationResponse> recentApplications) { this.recentApplications = recentApplications; }
}

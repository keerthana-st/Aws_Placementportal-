package com.placementportal.service;

import com.placementportal.entity.Job;
import com.placementportal.entity.Student;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class EligibilityService {

    public List<String> checkEligibility(Student student, Job job) {
        List<String> reasons = new ArrayList<>();

        if (!Boolean.TRUE.equals(job.getActive())) {
            reasons.add("This job opportunity is currently closed.");
        }

        if (job.getDeadline() != null && job.getDeadline().isBefore(LocalDate.now())) {
            reasons.add("Application deadline has passed (" + job.getDeadline() + ").");
        }

        if (job.getMinCgpa() != null) {
            if (student.getCgpa() == null) {
                reasons.add("Please update your CGPA (minimum required: " + job.getMinCgpa() + ").");
            } else if (student.getCgpa().compareTo(job.getMinCgpa()) < 0) {
                reasons.add("CGPA " + student.getCgpa() + " is below minimum " + job.getMinCgpa() + ".");
            }
        }

        if (job.getMinTenthPercentage() != null) {
            if (student.getTenthPercentage() == null) {
                reasons.add("Please update your 10th percentage (minimum: " + job.getMinTenthPercentage() + "%).");
            } else if (student.getTenthPercentage().compareTo(job.getMinTenthPercentage()) < 0) {
                reasons.add("10th percentage " + student.getTenthPercentage() + "% is below minimum " + job.getMinTenthPercentage() + "%.");
            }
        }

        if (job.getMinTwelfthPercentage() != null) {
            if (student.getTwelfthPercentage() == null) {
                reasons.add("Please update your 12th percentage (minimum: " + job.getMinTwelfthPercentage() + "%).");
            } else if (student.getTwelfthPercentage().compareTo(job.getMinTwelfthPercentage()) < 0) {
                reasons.add("12th percentage " + student.getTwelfthPercentage() + "% is below minimum " + job.getMinTwelfthPercentage() + "%.");
            }
        }

        if (job.getMaxActiveBacklogs() != null) {
            int backlogs = student.getActiveBacklogs() != null ? student.getActiveBacklogs() : 0;
            if (backlogs > job.getMaxActiveBacklogs()) {
                reasons.add("Active backlogs (" + backlogs + ") exceed maximum allowed (" + job.getMaxActiveBacklogs() + ").");
            }
        }

        if (job.getGraduationYear() != null) {
            if (student.getGraduationYear() == null || !student.getGraduationYear().equals(job.getGraduationYear())) {
                reasons.add("Eligible graduation year is " + job.getGraduationYear() + ".");
            }
        }

        if (job.getEligibleDepartments() != null && !job.getEligibleDepartments().isBlank()) {
            String deptSpec = job.getEligibleDepartments().trim();
            if (!deptSpec.equalsIgnoreCase("ALL")) {
                List<String> allowed = Arrays.stream(deptSpec.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(String::toUpperCase)
                        .toList();
                String studentDept = student.getDepartment() != null ? student.getDepartment().trim().toUpperCase() : "";
                if (studentDept.isEmpty() || !allowed.contains(studentDept)) {
                    reasons.add("Open to departments: " + job.getEligibleDepartments() + ".");
                }
            }
        }

        return reasons;
    }

    public boolean isEligible(Student student, Job job) {
        return checkEligibility(student, job).isEmpty();
    }
}

package com.placementportal.service;

import com.placementportal.entity.Job;
import com.placementportal.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EligibilityServiceTest {

    private EligibilityService eligibilityService;
    private Student student;
    private Job job;

    @BeforeEach
    void setUp() {
        eligibilityService = new EligibilityService();

        student = new Student();
        student.setCgpa(new BigDecimal("8.50"));
        student.setTenthPercentage(new BigDecimal("92.00"));
        student.setTwelfthPercentage(new BigDecimal("88.00"));
        student.setActiveBacklogs(0);
        student.setDepartment("CSE");
        student.setGraduationYear(2026);

        job = new Job();
        job.setActive(true);
        job.setDeadline(LocalDate.now().plusDays(10));
        job.setMinCgpa(new BigDecimal("7.50"));
        job.setMinTenthPercentage(new BigDecimal("75.00"));
        job.setMinTwelfthPercentage(new BigDecimal("75.00"));
        job.setMaxActiveBacklogs(0);
        job.setEligibleDepartments("CSE,IT");
        job.setGraduationYear(2026);
    }

    @Test
    void eligibleStudent_returnsNoReasons() {
        List<String> reasons = eligibilityService.checkEligibility(student, job);
        assertTrue(reasons.isEmpty());
        assertTrue(eligibilityService.isEligible(student, job));
    }

    @Test
    void lowCgpaAndWrongDepartment_returnsMultipleReasons() {
        student.setCgpa(new BigDecimal("6.80"));
        student.setDepartment("MECH");
        List<String> reasons = eligibilityService.checkEligibility(student, job);
        assertFalse(reasons.isEmpty());
        assertTrue(reasons.stream().anyMatch(r -> r.contains("CGPA")));
        assertTrue(reasons.stream().anyMatch(r -> r.contains("departments")));
    }

    @Test
    void allDepartments_allowsAnyDepartment() {
        job.setEligibleDepartments("ALL");
        student.setDepartment("CIVIL");
        assertTrue(eligibilityService.isEligible(student, job));
    }

    @Test
    void excessBacklogs_rejected() {
        student.setActiveBacklogs(2);
        List<String> reasons = eligibilityService.checkEligibility(student, job);
        assertTrue(reasons.stream().anyMatch(r -> r.toLowerCase().contains("backlog")));
    }

    @Test
    void closedJobAndPastDeadline_rejected() {
        job.setActive(false);
        job.setDeadline(LocalDate.now().minusDays(1));
        List<String> reasons = eligibilityService.checkEligibility(student, job);
        assertEquals(2, reasons.size());
    }
}

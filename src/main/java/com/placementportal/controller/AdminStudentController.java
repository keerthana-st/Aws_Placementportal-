package com.placementportal.controller;

import com.placementportal.dto.request.StatusUpdateRequest;
import com.placementportal.dto.request.StudentProfileUpdateRequest;
import com.placementportal.dto.response.StudentProfileResponse;
import com.placementportal.service.AdminStudentService;
import com.placementportal.service.ResumeStorageService;

import jakarta.validation.Valid;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/students")
public class AdminStudentController {

    private final AdminStudentService adminStudentService;
    private final ResumeStorageService resumeStorageService;

    public AdminStudentController(
            AdminStudentService adminStudentService,
            ResumeStorageService resumeStorageService) {
        this.adminStudentService = adminStudentService;
        this.resumeStorageService = resumeStorageService;
    }

    @GetMapping
    public ResponseEntity<List<StudentProfileResponse>> listStudents(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(adminStudentService.getStudents(search, department, active));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportStudentsCsv(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Boolean active) {
        List<StudentProfileResponse> students = adminStudentService.getStudents(search, department, active);
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Full Name,Register Number,Email,Mobile,College,Degree,Department,Admission Year,Graduation Year,CGPA,10th %,12th %,Active Backlogs,Skills,Active\n");
        for (StudentProfileResponse s : students) {
            sb.append(csv(s.getId())).append(',')
              .append(csv(s.getFullName())).append(',')
              .append(csv(s.getRegisterNumber())).append(',')
              .append(csv(s.getEmail())).append(',')
              .append(csv(s.getMobileNumber())).append(',')
              .append(csv(s.getCollegeName())).append(',')
              .append(csv(s.getDegree())).append(',')
              .append(csv(s.getDepartment())).append(',')
              .append(csv(s.getAdmissionYear())).append(',')
              .append(csv(s.getGraduationYear())).append(',')
              .append(csv(s.getCgpa())).append(',')
              .append(csv(s.getTenthPercentage())).append(',')
              .append(csv(s.getTwelfthPercentage())).append(',')
              .append(csv(s.getActiveBacklogs())).append(',')
              .append(csv(s.getSkills())).append(',')
              .append(csv(s.getActive())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"students.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentProfileResponse> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(adminStudentService.getStudentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentProfileResponse> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentProfileUpdateRequest request) {
        return ResponseEntity.ok(adminStudentService.updateStudent(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<StudentProfileResponse> updateStudentStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(adminStudentService.setStudentStatus(id, request.getActive()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteStudent(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean force) {
        adminStudentService.deleteStudent(id, force);
        return ResponseEntity.ok(Map.of("message", "Student deleted successfully"));
    }

    @GetMapping("/{id}/resume/download")
    public ResponseEntity<Resource> downloadStudentResume(@PathVariable Long id) {
        ResumeStorageService.DownloadedResume file =
                resumeStorageService.loadResumeByStudentId(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.fileName().replace("\"", "") + "\"")
                .body(file.resource());
    }

    private String csv(Object value) {
        if (value == null) return "";
        String s = String.valueOf(value).replace("\r", " ").replace("\n", " ");
        if (!s.isEmpty() && "=+-@\t".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}

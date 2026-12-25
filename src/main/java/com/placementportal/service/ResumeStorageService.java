package com.placementportal.service;

import com.placementportal.dto.response.ResumeResponse;
import com.placementportal.entity.Resume;
import com.placementportal.entity.Student;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.ResumeRepository;
import com.placementportal.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ResumeStorageService {

    private static final long MAX_FILE_SIZE = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx");

    private final Path uploadRoot;
    private final String storageMode;
    private final StudentRepository studentRepository;
    private final ResumeRepository resumeRepository;

    public ResumeStorageService(
            @Value("${app.storage.local-dir:uploads/resumes}") String localDir,
            @Value("${app.storage.mode:local}") String storageMode,
            StudentRepository studentRepository,
            ResumeRepository resumeRepository) {
        this.uploadRoot = Paths.get(localDir).toAbsolutePath().normalize();
        this.storageMode = storageMode;
        this.studentRepository = studentRepository;
        this.resumeRepository = resumeRepository;
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException ex) {
            throw new RuntimeException("Could not initialize resume upload directory", ex);
        }
    }

    @Transactional
    public ResumeResponse uploadResume(String studentEmail, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a resume file to upload");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Resume file size cannot exceed 5 MB");
        }

        String rawName = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf"
        );
        if (rawName.contains("..")) {
            throw new IllegalArgumentException("Invalid file name");
        }

        String extension = getExtension(rawName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Only PDF, DOC, and DOCX files are allowed");
        }

        Student student = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        String storedFileName = "student_" + student.getId() + "_" + UUID.randomUUID() + "." + extension;
        Path targetPath = uploadRoot.resolve(storedFileName).normalize();
        if (!targetPath.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("Invalid storage path");
        }

        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store resume file", ex);
        }

        // Deactivate previous active resumes in metadata table
        List<Resume> oldResumes = resumeRepository.findByStudentIdOrderByUploadedAtDesc(student.getId());
        for (Resume old : oldResumes) {
            if (Boolean.TRUE.equals(old.getActive())) {
                old.setActive(false);
            }
        }
        resumeRepository.saveAll(oldResumes);

        Resume resume = new Resume();
        resume.setStudent(student);
        resume.setOriginalFileName(rawName);
        resume.setStoredFileName(storedFileName);
        resume.setStorageType(storageMode.equalsIgnoreCase("s3") ? "S3" : "LOCAL");
        resume.setStoragePath(targetPath.toString());
        resume.setContentType(file.getContentType());
        resume.setFileSizeBytes(file.getSize());
        resume.setActive(true);
        Resume saved = resumeRepository.save(resume);

        student.setResumeFileName(rawName);
        student.setResumePath(targetPath.toString());
        student.setResumeUploadedAt(LocalDateTime.now());
        studentRepository.save(student);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ResumeResponse getActiveResumeMetadata(String studentEmail) {
        Student student = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return resumeRepository.findFirstByStudentIdAndActiveTrueOrderByUploadedAtDesc(student.getId())
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No resume uploaded yet"));
    }

    @Transactional(readOnly = true)
    public DownloadedResume loadResumeByStudentEmail(String studentEmail) {
        Student student = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return loadResumeForStudent(student);
    }

    @Transactional(readOnly = true)
    public DownloadedResume loadResumeByStudentId(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        return loadResumeForStudent(student);
    }

    private DownloadedResume loadResumeForStudent(Student student) {
        Resume resume = resumeRepository.findFirstByStudentIdAndActiveTrueOrderByUploadedAtDesc(student.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No resume uploaded for this student"));
        try {
            Path path = Paths.get(resume.getStoragePath()).normalize();
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Resume file not found on server");
            }
            return new DownloadedResume(
                    resource,
                    resume.getOriginalFileName(),
                    resume.getContentType() != null ? resume.getContentType() : "application/octet-stream"
            );
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Resume file path is invalid");
        }
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) return "";
        return filename.substring(idx + 1).toLowerCase();
    }

    private ResumeResponse mapToResponse(Resume r) {
        ResumeResponse resp = new ResumeResponse();
        resp.setId(r.getId());
        resp.setOriginalFileName(r.getOriginalFileName());
        resp.setStorageType(r.getStorageType());
        resp.setContentType(r.getContentType());
        resp.setFileSizeBytes(r.getFileSizeBytes());
        resp.setUploadedAt(r.getUploadedAt());
        return resp;
    }

    public record DownloadedResume(Resource resource, String fileName, String contentType) {}
}

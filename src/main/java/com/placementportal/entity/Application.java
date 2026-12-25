package com.placementportal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "applications",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_student_job", columnNames = {"student_id", "job_id"})
        },
        indexes = {
                @Index(name = "idx_applications_student", columnList = "student_id"),
                @Index(name = "idx_applications_job", columnList = "job_id"),
                @Index(name = "idx_applications_status", columnList = "status")
        }
)
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    @Column(name = "resume_snapshot_name", length = 255)
    private String resumeSnapshotName;

    @Column(name = "resume_snapshot_path", length = 500)
    private String resumeSnapshotPath;

    @Column(name = "cover_note", length = 1000)
    private String coverNote;

    @Column(name = "admin_remarks", length = 500)
    private String adminRemarks;

    @Column(name = "applied_at", nullable = false, updatable = false)
    private LocalDateTime appliedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        appliedAt = LocalDateTime.now();
        updatedAt = appliedAt;
        if (status == null) status = ApplicationStatus.APPLIED;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }

    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }

    public String getResumeSnapshotName() { return resumeSnapshotName; }
    public void setResumeSnapshotName(String resumeSnapshotName) { this.resumeSnapshotName = resumeSnapshotName; }

    public String getResumeSnapshotPath() { return resumeSnapshotPath; }
    public void setResumeSnapshotPath(String resumeSnapshotPath) { this.resumeSnapshotPath = resumeSnapshotPath; }

    public String getCoverNote() { return coverNote; }
    public void setCoverNote(String coverNote) { this.coverNote = coverNote; }

    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }

    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

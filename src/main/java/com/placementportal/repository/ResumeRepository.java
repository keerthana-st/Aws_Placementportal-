package com.placementportal.repository;

import com.placementportal.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Optional<Resume> findFirstByStudentIdAndActiveTrueOrderByUploadedAtDesc(Long studentId);
    List<Resume> findByStudentIdOrderByUploadedAtDesc(Long studentId);
    void deleteByStudentId(Long studentId);
}

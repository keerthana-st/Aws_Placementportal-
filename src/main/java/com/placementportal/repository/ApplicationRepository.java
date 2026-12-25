package com.placementportal.repository;

import com.placementportal.entity.Application;
import com.placementportal.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);

    Optional<Application> findByIdAndStudentId(Long id, Long studentId);

    List<Application> findByStudentIdOrderByAppliedAtDesc(Long studentId);

    List<Application> findTop10ByOrderByAppliedAtDesc();

    long countByStatus(ApplicationStatus status);

    long countByStudentId(Long studentId);

    long countByStudentIdAndStatus(Long studentId, ApplicationStatus status);

    long countByJobId(Long jobId);

    boolean existsByStudentIdAndStatus(Long studentId, ApplicationStatus status);

    void deleteByStudentId(Long studentId);

    @Query("SELECT COUNT(DISTINCT a.student.id) FROM Application a WHERE a.status = :status")
    long countDistinctStudentsByStatus(@Param("status") ApplicationStatus status);

    @Query("""
            SELECT a FROM Application a
            WHERE (:companyId IS NULL OR a.job.company.id = :companyId)
              AND (:jobId IS NULL OR a.job.id = :jobId)
              AND (:status IS NULL OR a.status = :status)
              AND (:search IS NULL OR LOWER(a.student.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.student.email) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.student.registerNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.job.title) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY a.appliedAt DESC
            """)
    List<Application> filterApplications(
            @Param("companyId") Long companyId,
            @Param("jobId") Long jobId,
            @Param("status") ApplicationStatus status,
            @Param("search") String search
    );
}

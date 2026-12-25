package com.placementportal.repository;

import com.placementportal.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    long countByActiveTrue();
    List<Job> findAllByOrderByCreatedAtDesc();
    List<Job> findByActiveTrueOrderByCreatedAtDesc();
    List<Job> findByCompanyIdOrderByCreatedAtDesc(Long companyId);
    long countByCompanyId(Long companyId);
    long countByPlacementDriveId(Long driveId);
}

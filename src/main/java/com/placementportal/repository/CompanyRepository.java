package com.placementportal.repository;

import com.placementportal.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    long countByActiveTrue();
    List<Company> findAllByOrderByNameAsc();
    List<Company> findByActiveTrueOrderByNameAsc();
}

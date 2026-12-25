package com.placementportal.repository;

import com.placementportal.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    boolean existsByRegisterNumberAndCollegeName(String registerNumber, String collegeName);

    Optional<Student> findByEmail(String email);

    long countByActiveTrue();

    long countByActiveFalse();

    @Query("""
            SELECT s FROM Student s
            WHERE (:search IS NULL OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:department IS NULL OR LOWER(s.department) = LOWER(:department))
              AND (:active IS NULL OR s.active = :active)
            ORDER BY s.createdAt DESC
            """)
    List<Student> searchStudents(
            @Param("search") String search,
            @Param("department") String department,
            @Param("active") Boolean active
    );
}

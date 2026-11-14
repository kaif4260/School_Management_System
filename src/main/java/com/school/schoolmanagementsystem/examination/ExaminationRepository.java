package com.school.schoolmanagementsystem.examination;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.List;

public interface ExaminationRepository
        extends JpaRepository<Examination, Long> {

    boolean existsByNameIgnoreCaseAndAcademicYear(
            String name,
            String academicYear
    );

    List<Examination> findByAcademicYear(
            String academicYear
    );

    List<Examination> findByStatus(
            ExaminationStatus status
    );
    // Find an examination by name and academic year
    Optional<Examination> findByNameIgnoreCaseAndAcademicYear( String name, String academicYear );

    @Query("""
            SELECT e
            FROM Examination e
            WHERE
                LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(e.academicYear) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Examination> searchExaminations(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
            SELECT e
            FROM Examination e
            WHERE
                (
                    LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(e.academicYear) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                AND e.status = :status
            """)
    Page<Examination> searchExaminationsByStatus(
            @Param("keyword") String keyword,
            @Param("status") ExaminationStatus status,
            Pageable pageable
    );
}
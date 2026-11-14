package com.school.schoolmanagementsystem.subject;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SubjectRepository
        extends JpaRepository<Subject, Long> {

    Optional<Subject> findByCodeIgnoreCase(String code);

    Optional<Subject> findByNameIgnoreCase(String name);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByCodeIgnoreCaseAndIdNot(
            String code,
            Long id
    );

    boolean existsByNameIgnoreCaseAndIdNot(
            String name,
            Long id
    );

    @Query("""
        SELECT s
        FROM Subject s
        WHERE
            LOWER(s.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
        """)
    Page<Subject> searchSubjects(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
        SELECT s
        FROM Subject s
        WHERE
            (
                LOWER(s.code) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND s.status = :status
        """)
    Page<Subject> searchSubjectsByStatus(
            @Param("keyword") String keyword,
            @Param("status") SubjectStatus status,
            Pageable pageable
    );
}
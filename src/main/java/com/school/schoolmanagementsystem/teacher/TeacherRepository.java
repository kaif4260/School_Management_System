package com.school.schoolmanagementsystem.teacher;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TeacherRepository
        extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByEmployeeId(String employeeId);

    Optional<Teacher> findByEmail(String email);

    Optional<Teacher> findByPhone(String phone);

    boolean existsByEmployeeId(String employeeId);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmployeeIdAndIdNot(
            String employeeId,
            Long id
    );

    boolean existsByEmailAndIdNot(
            String email,
            Long id
    );

    boolean existsByPhoneAndIdNot(
            String phone,
            Long id
    );

    // SEARCH BY NAME, EMPLOYEE ID, EMAIL OR PHONE
    @Query("""
            SELECT t
            FROM Teacher t
            WHERE
                LOWER(t.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(t.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(t.employeeId) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(t.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR t.phone LIKE CONCAT('%', :keyword, '%')
            """)
    Page<Teacher> searchTeachers(
            String keyword,
            Pageable pageable
    );

    // SEARCH + STATUS
    @Query("""
            SELECT t
            FROM Teacher t
            WHERE
                (
                    LOWER(t.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(t.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(t.employeeId) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(t.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR t.phone LIKE CONCAT('%', :keyword, '%')
                )
                AND t.status = :status
            """)
    Page<Teacher> searchTeachersByStatus(
            String keyword,
            TeacherStatus status,
            Pageable pageable
    );
}
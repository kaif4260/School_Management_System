package com.school.schoolmanagementsystem.student;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmail(String email);

    Optional<Student> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    // SEARCH STUDENTS
    @Query("""
            SELECT s
            FROM Student s
            WHERE
                LOWER(s.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR s.phone LIKE CONCAT('%', :keyword, '%')
            """)
    Page<Student> searchStudents(
            String keyword,
            Pageable pageable
    );
}
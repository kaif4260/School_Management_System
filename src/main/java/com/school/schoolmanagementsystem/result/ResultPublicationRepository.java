
package com.school.schoolmanagementsystem.result;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResultPublicationRepository
        extends JpaRepository<ResultPublication, Long> {

    boolean existsByEnrollmentIdAndExaminationId(
            Long enrollmentId,
            Long examinationId
    );

    Optional<ResultPublication> findByEnrollmentIdAndExaminationId(
            Long enrollmentId,
            Long examinationId
    );
}
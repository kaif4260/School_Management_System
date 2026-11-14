package com.school.schoolmanagementsystem.section;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SectionRepository
        extends JpaRepository<Section, Long> {

    boolean existsByNameIgnoreCaseAndSchoolClassId(
            String name,
            Long classId
    );

    boolean existsByNameIgnoreCaseAndSchoolClassIdAndIdNot(
            String name,
            Long classId,
            Long id
    );

    List<Section> findBySchoolClassId(Long classId);

    // SEARCH
    Page<Section> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    // SEARCH + CLASS FILTER
    Page<Section> findByNameContainingIgnoreCaseAndSchoolClassId(
            String name,
            Long classId,
            Pageable pageable
    );

    // SEARCH + STATUS FILTER
    Page<Section> findByNameContainingIgnoreCaseAndStatus(
            String name,
            SectionStatus status,
            Pageable pageable
    );

    // SEARCH + CLASS + STATUS FILTER
    Page<Section> findByNameContainingIgnoreCaseAndSchoolClassIdAndStatus(
            String name,
            Long classId,
            SectionStatus status,
            Pageable pageable
    );

    Page<Section> findBySchoolClassId(
            Long classId,
            Pageable pageable
    );
}
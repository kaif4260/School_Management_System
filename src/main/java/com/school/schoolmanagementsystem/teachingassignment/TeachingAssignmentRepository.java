package com.school.schoolmanagementsystem.teachingassignment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeachingAssignmentRepository
        extends JpaRepository<TeachingAssignment, Long> {

    boolean existsByTeacherIdAndSubjectIdAndSchoolClassIdAndSectionId(
            Long teacherId,
            Long subjectId,
            Long classId,
            Long sectionId
    );

    boolean existsByTeacher_IdAndSubject_IdAndSchoolClass_IdAndSection_IdAndStatus(
            Long teacherId,
            Long subjectId,
            Long classId,
            Long sectionId,
            AssignmentStatus status
    );

    List<TeachingAssignment> findByTeacherId(
            Long teacherId
    );

    List<TeachingAssignment> findBySubjectId(
            Long subjectId
    );

    List<TeachingAssignment> findBySchoolClassId(
            Long classId
    );

    List<TeachingAssignment> findBySectionId(
            Long sectionId
    );
}
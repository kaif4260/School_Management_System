
package com.school.schoolmanagementsystem.result;

import com.school.schoolmanagementsystem.enrollment.StudentEnrollment;
import com.school.schoolmanagementsystem.enrollment.StudentEnrollmentRepository;
import com.school.schoolmanagementsystem.examination.Examination;
import com.school.schoolmanagementsystem.examination.ExaminationRepository;
import com.school.schoolmanagementsystem.examinationsubject.ExaminationSubject;
import com.school.schoolmanagementsystem.examinationsubject.ExaminationSubjectRepository;
import com.school.schoolmanagementsystem.studentmarks.StudentMarks;
import com.school.schoolmanagementsystem.studentmarks.StudentMarksRepository;
import com.school.schoolmanagementsystem.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ResultPublicationService {

    private static final String MID_TERM = "Mid Term Examination";
    private static final String ANNUAL_EXAM = "Annual Examination";

    private final ResultPublicationRepository publicationRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final ExaminationRepository examinationRepository;
    private final StudentMarksRepository studentMarksRepository;
    private final ExaminationSubjectRepository examinationSubjectRepository;

    public ResultPublicationService(
            ResultPublicationRepository publicationRepository,
            StudentEnrollmentRepository enrollmentRepository,
            ExaminationRepository examinationRepository,
            StudentMarksRepository studentMarksRepository,
            ExaminationSubjectRepository examinationSubjectRepository) {

        this.publicationRepository = publicationRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.examinationRepository = examinationRepository;
        this.studentMarksRepository = studentMarksRepository;
        this.examinationSubjectRepository = examinationSubjectRepository;
    }

    @Transactional
    public void publishResult(
            Long enrollmentId,
            Long examinationId,
            String adminEmail) {

        // Find the student's enrollment.
        StudentEnrollment enrollment = enrollmentRepository
                .findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Enrollment not found with id: " + enrollmentId
                ));

        // Find examinations belonging to the student's academic year.
        List<Examination> academicYearExaminations =
                examinationRepository.findByAcademicYear(
                        enrollment.getAcademicYear()
                );

        // Find Mid Term and Annual Exam by their exact names.
        Examination midTerm = academicYearExaminations.stream()
                .filter(exam -> MID_TERM.equalsIgnoreCase(exam.getName()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Mid Term examination not found for academic year: "
                                + enrollment.getAcademicYear()
                ));

        Examination annualExam = academicYearExaminations.stream()
                .filter(exam -> ANNUAL_EXAM.equalsIgnoreCase(exam.getName()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Annual Exam not found for academic year: "
                                + enrollment.getAcademicYear()
                ));

        // The final result must be published against Annual Exam.
        if (!annualExam.getId().equals(examinationId)) {
            throw new IllegalArgumentException(
                    "Select Annual Exam to publish the final result."
            );
        }

        // Prevent duplicate final publication.
        boolean alreadyPublished =
                publicationRepository.existsByEnrollmentIdAndExaminationId(
                        enrollmentId,
                        annualExam.getId()
                );

        if (alreadyPublished) {
            throw new IllegalArgumentException(
                    "This student's final result has already been published."
            );
        }

        // Retrieve all marks recorded for this enrollment once.
        List<StudentMarks> marksList =
                studentMarksRepository.findByEnrollmentId(enrollmentId);

        // Validate both examinations independently.
        validateAllSubjectMarks(
                midTerm,
                enrollment,
                marksList
        );

        validateAllSubjectMarks(
                annualExam,
                enrollment,
                marksList
        );

        // Save exactly one publication, referencing Annual Exam.
        ResultPublication publication = new ResultPublication();
        publication.setEnrollment(enrollment);
        publication.setExamination(annualExam);
        publication.setPublishedBy(adminEmail);
        publication.setPublishedAt(LocalDateTime.now());

        publicationRepository.save(publication);
    }

    private void validateAllSubjectMarks(
            Examination examination,
            StudentEnrollment enrollment,
            List<StudentMarks> marksList) {

        List<ExaminationSubject> requiredSubjects =
                examinationSubjectRepository
                        .findByExaminationIdAndSchoolClassId(
                                examination.getId(),
                                enrollment.getSchoolClass().getId()
                        );

        if (requiredSubjects.isEmpty()) {
            throw new IllegalArgumentException(
                    "No subjects are configured for "
                            + examination.getName()
                            + " and this student's class."
            );
        }

        // Collect examination-subject IDs for which marks exist.
        Set<Long> enteredExaminationSubjectIds = marksList.stream()
                .filter(marks -> marks.getExaminationSubject() != null)
                .filter(marks -> marks.getExaminationSubject()
                        .getExamination() != null)
                .filter(marks -> examination.getId().equals(
                        marks.getExaminationSubject()
                                .getExamination().getId()
                ))
                .map(marks -> marks.getExaminationSubject().getId())
                .collect(Collectors.toSet());

        // Identify required subjects with no marks.
        List<String> missingSubjects = requiredSubjects.stream()
                .filter(subject ->
                        !enteredExaminationSubjectIds.contains(subject.getId()))
                .map(subject -> subject.getSubject().getName())
                .toList();

        if (!missingSubjects.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot publish final result. Marks are missing for "
                            + examination.getName()
                            + " in the following subjects: "
                            + String.join(", ", missingSubjects)
            );
        }
    }
}
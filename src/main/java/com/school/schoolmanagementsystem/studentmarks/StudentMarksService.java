package com.school.schoolmanagementsystem.studentmarks;

import com.school.schoolmanagementsystem.enrollment.StudentEnrollment;
import com.school.schoolmanagementsystem.enrollment.StudentEnrollmentRepository;
import com.school.schoolmanagementsystem.examinationsubject.ExaminationSubject;
import com.school.schoolmanagementsystem.examinationsubject.ExaminationSubjectRepository;
import com.school.schoolmanagementsystem.exception.DuplicateResourceException;
import com.school.schoolmanagementsystem.exception.ResourceNotFoundException;
import com.school.schoolmanagementsystem.studentmarks.dto.StudentMarksRequestDTO;
import com.school.schoolmanagementsystem.studentmarks.dto.StudentMarksResponseDTO;

import com.school.schoolmanagementsystem.teacher.Teacher;
import com.school.schoolmanagementsystem.teacher.TeacherRepository;
import com.school.schoolmanagementsystem.teachingassignment.AssignmentStatus;
import com.school.schoolmanagementsystem.teachingassignment.TeachingAssignmentRepository;
import org.springframework.security.access.AccessDeniedException;

import com.school.schoolmanagementsystem.result.ResultPublicationRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.school.schoolmanagementsystem.studentmarks.dto.StudentMarksStatusDTO;

import java.util.List;

@Service
public class StudentMarksService {

    private final StudentMarksRepository studentMarksRepository;

    private final StudentEnrollmentRepository
            studentEnrollmentRepository;

    private final ExaminationSubjectRepository
            examinationSubjectRepository;

    private final TeacherRepository teacherRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final ResultPublicationRepository publicationRepository;


    public StudentMarksService(
            StudentMarksRepository studentMarksRepository,
            StudentEnrollmentRepository studentEnrollmentRepository,
            ExaminationSubjectRepository examinationSubjectRepository,
            TeacherRepository teacherRepository,
            TeachingAssignmentRepository teachingAssignmentRepository,
            ResultPublicationRepository publicationRepository) {

        this.studentMarksRepository =
                studentMarksRepository;

        this.studentEnrollmentRepository =
                studentEnrollmentRepository;

        this.examinationSubjectRepository =
                examinationSubjectRepository;

        this.teacherRepository = teacherRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.publicationRepository = publicationRepository;
    }

    private void validateResultNotPublished(
            Long enrollmentId,
            Long examinationId) {

        if (publicationRepository
                .existsByEnrollmentIdAndExaminationId(
                        enrollmentId,
                        examinationId)) {

            throw new AccessDeniedException(
                    "Marks cannot be changed after the result is published"
            );
        }
    }

    private void validateTeacherAssignment(
            String email,
            StudentEnrollment enrollment,
            ExaminationSubject examinationSubject) {

        Teacher teacher = teacherRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException(
                        "No teacher profile is linked to this account"
                ));

        Long teacherId = teacher.getId();
        Long subjectId = examinationSubject.getSubject().getId();
        Long classId = enrollment.getSchoolClass().getId();
        Long sectionId = enrollment.getSection().getId();

        boolean assigned = teachingAssignmentRepository
                .existsByTeacher_IdAndSubject_IdAndSchoolClass_IdAndSection_IdAndStatus(
                        teacherId,
                        subjectId,
                        classId,
                        sectionId,
                        AssignmentStatus.ACTIVE
                );

        if (!assigned) {
            throw new AccessDeniedException(
                    "You are not assigned to teach this subject, class and section"
            );
        }
    }

    // CREATE MARKS

    public StudentMarksResponseDTO create(
            StudentMarksRequestDTO request,String email,
            boolean isAdmin) {

        StudentEnrollment enrollment =
                studentEnrollmentRepository.findById(
                        request.getEnrollmentId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Enrollment not found with id: "
                                        + request.getEnrollmentId()
                        )
                );


        ExaminationSubject examinationSubject =
                examinationSubjectRepository.findById(
                        request.getExaminationSubjectId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Examination subject not found with id: "
                                        + request.getExaminationSubjectId()
                        )
                );
        if (!enrollment.getSchoolClass().getId()
                .equals(examinationSubject.getSchoolClass().getId())) {
            throw new IllegalArgumentException(
                    "Student is not enrolled in the class for this examination subject"
            );
        }

        if (!isAdmin) {
            validateTeacherAssignment(email, enrollment, examinationSubject);
        }
        if (request.getObtainedMarks() < 0) {
            throw new IllegalArgumentException(
                    "Obtained marks cannot be negative"
            );
        }
        validateResultNotPublished(
                enrollment.getId(),
                examinationSubject.getExamination().getId()
        );


        // Prevent duplicate marks
        if (studentMarksRepository
                .existsByEnrollmentIdAndExaminationSubjectId(
                        request.getEnrollmentId(),
                        request.getExaminationSubjectId()
                )) {

            throw new DuplicateResourceException(
                    "Marks already exist for this enrollment "
                            + "and examination subject"
            );
        }

        // CHECK CLASS

//        Long enrollmentClassId =
//                enrollment
//                        .getSchoolClass()
//                        .getId();
//
//        Long examinationClassId =
//                examinationSubject
//                        .getSchoolClass()
//                        .getId();


//        if (!enrollmentClassId.equals(examinationClassId)) {
//
//            throw new IllegalArgumentException(
//                    "Student is not enrolled in the class "
//                            + "for this examination subject"
//            );
//        }

        // CHECK MAXIMUM MARKS

        if (request.getObtainedMarks()
                > examinationSubject.getMaxMarks()) {

            throw new IllegalArgumentException(
                    "Obtained marks cannot be greater than "
                            + "maximum marks: "
                            + examinationSubject.getMaxMarks()
            );
        }

        // CREATE MARKS

        StudentMarks studentMarks =
                new StudentMarks();

        studentMarks.setEnrollment(enrollment);

        studentMarks.setExaminationSubject(
                examinationSubject
        );

        studentMarks.setObtainedMarks(
                request.getObtainedMarks()
        );


        StudentMarks saved =
                studentMarksRepository.save(
                        studentMarks
                );


        return convertToResponse(saved);
    }

    // GET ALL

    public List<StudentMarksResponseDTO> getAll() {

        return studentMarksRepository
                .findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET BY ID

    public StudentMarksResponseDTO getById(Long id) {

        StudentMarks marks =
                studentMarksRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Marks not found with id: "
                                                + id
                                )
                        );

        return convertToResponse(marks);
    }

    // GET MARKS BY STUDENT

    public List<StudentMarksResponseDTO>
    getByStudent(Long studentId) {

        List<StudentEnrollment> enrollments =
                studentEnrollmentRepository
                        .findByStudentId(studentId);

        if (enrollments.isEmpty()) {

            throw new ResourceNotFoundException(
                    "No enrollment found for student id: "
                            + studentId
            );
        }

        return enrollments
                .stream()
                .flatMap(enrollment ->
                        studentMarksRepository
                                .findByEnrollmentId(
                                        enrollment.getId()
                                )
                                .stream()
                )
                .map(this::convertToResponse)
                .toList();
    }

    // GET MARKS BY ENROLLMENT

    public List<StudentMarksResponseDTO>
    getByEnrollment(Long enrollmentId) {

        if (!studentEnrollmentRepository
                .existsById(enrollmentId)) {

            throw new ResourceNotFoundException(
                    "Enrollment not found with id: "
                            + enrollmentId
            );
        }

        return studentMarksRepository
                .findByEnrollmentId(enrollmentId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET MARKS BY EXAMINATION SUBJECT

    public List<StudentMarksResponseDTO>
    getByExaminationSubject(
            Long examinationSubjectId) {

        if (!examinationSubjectRepository
                .existsById(examinationSubjectId)) {

            throw new ResourceNotFoundException(
                    "Examination subject not found with id: "
                            + examinationSubjectId
            );
        }

        return studentMarksRepository
                .findByExaminationSubjectId(
                        examinationSubjectId
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET MARKS BY EXAMINATION

    public List<StudentMarksResponseDTO>
    getByExamination(Long examinationId) {

        return studentMarksRepository
                .findByExaminationSubject_Examination_Id(
                        examinationId
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


// GET MARKS ASSIGNMENT STATUS FOR AN EXAMINATION SUBJECT

    @Transactional(readOnly = true)
    public List<StudentMarksStatusDTO> getMarksStatus(
            Long examinationSubjectId,
            Long sectionId) {

        ExaminationSubject examinationSubject =
                examinationSubjectRepository.findById(
                        examinationSubjectId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Examination subject not found with id: "
                                        + examinationSubjectId
                        )
                );

        Long classId = examinationSubject
                .getSchoolClass()
                .getId();

        String academicYear = examinationSubject
                .getExamination()
                .getAcademicYear();

        List<StudentEnrollment> enrollments =
                studentEnrollmentRepository.findBySchoolClassId(classId);

        return enrollments.stream()
                .filter(enrollment ->
                        academicYear.equals(enrollment.getAcademicYear()))
                .filter(enrollment ->
                        sectionId == null
                                || sectionId.equals(
                                enrollment.getSection().getId()))
                .map(enrollment -> {

                    StudentMarks marks = studentMarksRepository
                            .findByEnrollmentIdAndExaminationSubjectId(
                                    enrollment.getId(),
                                    examinationSubjectId
                            )
                            .orElse(null);

                    Integer obtainedMarks = marks == null
                            ? null
                            : marks.getObtainedMarks();

                    Double percentage = null;

                    if (obtainedMarks != null
                            && examinationSubject.getMaxMarks() != null
                            && examinationSubject.getMaxMarks() > 0) {

                        percentage = Math.round(
                                (double) obtainedMarks
                                        / examinationSubject.getMaxMarks()
                                        * 10000.0
                        ) / 100.0;
                    }

                    String studentName =
                            enrollment.getStudent().getFirstName()
                                    + " "
                                    + enrollment.getStudent().getLastName();

                    return new StudentMarksStatusDTO(
                            enrollment.getId(),
                            enrollment.getStudent().getId(),
                            studentName,
                            enrollment.getSchoolClass().getId(),
                            enrollment.getSchoolClass().getName(),
                            enrollment.getSection().getId(),
                            enrollment.getSection().getName(),
                            enrollment.getAcademicYear(),
                            examinationSubject.getExamination().getId(),
                            examinationSubject.getExamination().getName(),
                            examinationSubject.getId(),
                            examinationSubject.getSubject().getId(),
                            examinationSubject.getSubject().getName(),
                            examinationSubject.getMaxMarks(),
                            examinationSubject.getPassMarks(),
                            obtainedMarks,
                            percentage,
                            marks == null ? "PENDING" : "ASSIGNED"
                    );
                })
                .toList();
    }


    @Transactional(readOnly = true)
    public List<StudentMarksStatusDTO> getTeacherMarksStatus(
            Long examinationSubjectId,
            Long sectionId,
            String email) {

        Teacher teacher = teacherRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException(
                        "No teacher profile is linked to this account"
                ));

        ExaminationSubject examinationSubject =
                examinationSubjectRepository.findById(examinationSubjectId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Examination subject not found with id: "
                                        + examinationSubjectId
                        ));

        Long classId = examinationSubject.getSchoolClass().getId();
        Long subjectId = examinationSubject.getSubject().getId();
        String academicYear =
                examinationSubject.getExamination().getAcademicYear();

        // Only active assignments for this teacher, subject and class.
        List<Long> assignedSectionIds =
                teachingAssignmentRepository.findByTeacherId(teacher.getId())
                        .stream()
                        .filter(assignment ->
                                assignment.getStatus() == AssignmentStatus.ACTIVE)
                        .filter(assignment ->
                                assignment.getSubject().getId().equals(subjectId))
                        .filter(assignment ->
                                assignment.getSchoolClass().getId().equals(classId))
                        .filter(assignment ->
                                sectionId == null
                                        || assignment.getSection().getId()
                                        .equals(sectionId))
                        .map(assignment -> assignment.getSection().getId())
                        .distinct()
                        .toList();

        if (assignedSectionIds.isEmpty()) {
            throw new AccessDeniedException(
                    "You are not actively assigned to this subject, class and section"
            );
        }

        return studentEnrollmentRepository.findBySchoolClassId(classId)
                .stream()
                .filter(enrollment ->
                        academicYear.equals(enrollment.getAcademicYear()))
                .filter(enrollment ->
                        assignedSectionIds.contains(
                                enrollment.getSection().getId()))
                .map(enrollment -> {
                    StudentMarks marks =
                            studentMarksRepository
                                    .findByEnrollmentIdAndExaminationSubjectId(
                                            enrollment.getId(),
                                            examinationSubjectId
                                    )
                                    .orElse(null);

                    Integer obtainedMarks = marks == null
                            ? null
                            : marks.getObtainedMarks();

                    Double percentage = null;

                    if (obtainedMarks != null
                            && examinationSubject.getMaxMarks() != null
                            && examinationSubject.getMaxMarks() > 0) {
                        percentage = Math.round(
                                (double) obtainedMarks
                                        / examinationSubject.getMaxMarks()
                                        * 10000.0
                        ) / 100.0;
                    }

                    String studentName =
                            enrollment.getStudent().getFirstName()
                                    + " "
                                    + enrollment.getStudent().getLastName();

                    return new StudentMarksStatusDTO(
                            enrollment.getId(),
                            enrollment.getStudent().getId(),
                            studentName,
                            enrollment.getSchoolClass().getId(),
                            enrollment.getSchoolClass().getName(),
                            enrollment.getSection().getId(),
                            enrollment.getSection().getName(),
                            enrollment.getAcademicYear(),
                            examinationSubject.getExamination().getId(),
                            examinationSubject.getExamination().getName(),
                            examinationSubject.getId(),
                            examinationSubject.getSubject().getId(),
                            examinationSubject.getSubject().getName(),
                            examinationSubject.getMaxMarks(),
                            examinationSubject.getPassMarks(),
                            obtainedMarks,
                            percentage,
                            marks == null ? "PENDING" : "ASSIGNED"
                    );
                })
                .toList();
    }

    // UPDATE MARKS

    public StudentMarksResponseDTO update(
            Long id,
            StudentMarksRequestDTO request,
            String email,
            boolean isAdmin) {

        StudentMarks marks =
                studentMarksRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Marks not found with id: "
                                                + id
                                )
                        );


        StudentEnrollment enrollment =
                studentEnrollmentRepository.findById(
                        request.getEnrollmentId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Enrollment not found with id: "
                                        + request.getEnrollmentId()
                        )
                );


        ExaminationSubject examinationSubject =
                examinationSubjectRepository.findById(
                        request.getExaminationSubjectId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Examination subject not found with id: "
                                        + request.getExaminationSubjectId()
                        )
                );

        if (!enrollment.getSchoolClass().getId()
                .equals(examinationSubject.getSchoolClass().getId())) {
            throw new IllegalArgumentException(
                    "Student is not enrolled in the class for this examination subject"
            );
        }

        validateResultNotPublished(
                marks.getEnrollment().getId(),
                marks.getExaminationSubject()
                        .getExamination()
                        .getId()
        );

        validateResultNotPublished(
                enrollment.getId(),
                examinationSubject.getExamination().getId()
        );

        if (!isAdmin) {
            boolean sameEnrollment = marks.getEnrollment().getId()
                    .equals(request.getEnrollmentId());

            boolean sameExamSubject = marks.getExaminationSubject().getId()
                    .equals(request.getExaminationSubjectId());

            if (!sameEnrollment || !sameExamSubject) {
                throw new AccessDeniedException(
                        "Teachers cannot move marks to another student or examination subject"
                );
            }
        }


        // Check class
//        if (!enrollment
//                .getSchoolClass()
//                .getId()
//                .equals(
//                        examinationSubject
//                                .getSchoolClass()
//                                .getId()
//                )) {
//
//            throw new IllegalArgumentException(
//                    "Student is not enrolled in the class "
//                            + "for this examination subject"
//            );
//        }

        if (!isAdmin) {
            validateTeacherAssignment(email, enrollment, examinationSubject);
        }

        if (request.getObtainedMarks() < 0) {
            throw new IllegalArgumentException(
                    "Obtained marks cannot be negative"
            );
        }


        // Check maximum marks
        if (request.getObtainedMarks()
                > examinationSubject.getMaxMarks()) {

            throw new IllegalArgumentException(
                    "Obtained marks cannot be greater than "
                            + "maximum marks: "
                            + examinationSubject.getMaxMarks()
            );
        }


        marks.setEnrollment(enrollment);

        marks.setExaminationSubject(
                examinationSubject
        );

        marks.setObtainedMarks(
                request.getObtainedMarks()
        );


        StudentMarks updated =
                studentMarksRepository.save(
                        marks
                );


        return convertToResponse(updated);
    }

    // DELETE

    public void delete(Long id) {

        StudentMarks marks =
                studentMarksRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Marks not found with id: "
                                                + id
                                )
                        );

        validateResultNotPublished(
                marks.getEnrollment().getId(),
                marks.getExaminationSubject()
                        .getExamination()
                        .getId()
        );

        studentMarksRepository.delete(marks);
    }

    // CONVERT ENTITY → RESPONSE

    private StudentMarksResponseDTO
    convertToResponse(StudentMarks marks) {

        StudentEnrollment enrollment =
                marks.getEnrollment();

        ExaminationSubject examSubject =
                marks.getExaminationSubject();


        double percentage =
                ((double) marks.getObtainedMarks()
                        / examSubject.getMaxMarks())
                        * 100;


        String grade =
                calculateGrade(percentage);


        String studentName =
                enrollment
                        .getStudent()
                        .getFirstName()
                        + " "
                        + enrollment
                        .getStudent()
                        .getLastName();


        return new StudentMarksResponseDTO(

                marks.getId(),

                enrollment.getId(),

                enrollment
                        .getStudent()
                        .getId(),

                studentName,

                examSubject
                        .getExamination()
                        .getId(),

                examSubject
                        .getExamination()
                        .getName(),

                examSubject.getId(),

                examSubject
                        .getSubject()
                        .getId(),

                examSubject
                        .getSubject()
                        .getName(),

                enrollment
                        .getSchoolClass()
                        .getId(),

                enrollment
                        .getSchoolClass()
                        .getName(),

                enrollment
                        .getSection()
                        .getId(),

                enrollment
                        .getSection()
                        .getName(),

                enrollment.getAcademicYear(),

                examSubject.getMaxMarks(),

                examSubject.getPassMarks(),

                marks.getObtainedMarks(),

                Math.round(percentage * 100.0) / 100.0,

                grade,

                examSubject.getExamDate()
        );
    }

    // GRADE

    private String calculateGrade(
            double percentage) {

        if (percentage >= 90) {
            return "A+";
        }

        if (percentage >= 80) {
            return "A";
        }

        if (percentage >= 70) {
            return "B+";
        }

        if (percentage >= 60) {
            return "B";
        }

        if (percentage >= 50) {
            return "C";
        }

        if (percentage >= 40) {
            return "D";
        }

        return "F";
    }
}
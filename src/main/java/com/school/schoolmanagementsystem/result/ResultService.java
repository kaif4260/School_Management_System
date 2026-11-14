
package com.school.schoolmanagementsystem.result;

import com.school.schoolmanagementsystem.enrollment.StudentEnrollment;
import com.school.schoolmanagementsystem.enrollment.StudentEnrollmentRepository;
import com.school.schoolmanagementsystem.examination.Examination;
import com.school.schoolmanagementsystem.examination.ExaminationRepository;
import com.school.schoolmanagementsystem.studentmarks.StudentMarks;
import com.school.schoolmanagementsystem.studentmarks.StudentMarksRepository;
import com.school.schoolmanagementsystem.result.dto.ExaminationResultDTO;
import com.school.schoolmanagementsystem.result.dto.FinalSubjectResultDTO;
import com.school.schoolmanagementsystem.result.dto.ResultResponseDTO;
import com.school.schoolmanagementsystem.result.dto.SubjectResultDTO;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ResultService {

    private static final String MID_TERM = "Mid Term Examination";
    private static final String ANNUAL_EXAM = "Annual Examination";

    private static final double MID_TERM_WEIGHT = 0.20;
    private static final double ANNUAL_WEIGHT = 0.80;

    private final StudentEnrollmentRepository studentEnrollmentRepository;
    private final StudentMarksRepository studentMarksRepository;
    private final ExaminationRepository examinationRepository;
    private final ResultPublicationRepository publicationRepository;

    public ResultService(
            StudentEnrollmentRepository studentEnrollmentRepository,
            StudentMarksRepository studentMarksRepository,
            ExaminationRepository examinationRepository,
            ResultPublicationRepository publicationRepository) {

        this.studentEnrollmentRepository = studentEnrollmentRepository;
        this.studentMarksRepository = studentMarksRepository;
        this.examinationRepository = examinationRepository;
        this.publicationRepository = publicationRepository;
    }

    public ResultResponseDTO getResult(
            Long enrollmentId,
            Long examinationId) {

        StudentEnrollment enrollment =
                studentEnrollmentRepository.findById(enrollmentId)
                        .orElseThrow(() -> new RuntimeException(
                                "Enrollment not found: " + enrollmentId
                        ));

        Examination requestedExam =
                examinationRepository.findById(examinationId)
                        .orElseThrow(() -> new RuntimeException(
                                "Examination not found: " + examinationId
                        ));

        if (!enrollment.getAcademicYear().equals(
                requestedExam.getAcademicYear())) {
            throw new IllegalArgumentException(
                    "Examination does not belong to this enrollment's academic year."
            );
        }

        List<Examination> exams =
                examinationRepository.findByAcademicYear(
                        enrollment.getAcademicYear()
                );

        Examination midTerm = findExam(exams, MID_TERM);
        Examination annual = findExam(exams, ANNUAL_EXAM);

        // Only the published Annual Examination record represents
        // publication of the complete final result.
        boolean published =
                publicationRepository.existsByEnrollmentIdAndExaminationId(
                        enrollmentId,
                        annual.getId()
                );

        if (!published) {
            throw new AccessDeniedException(
                    "This student's final result has not been published."
            );
        }

        List<StudentMarks> marks =
                studentMarksRepository.findByEnrollmentId(enrollmentId);

        ExaminationResultDTO midResult =
                buildExaminationResult(midTerm, marks);

        ExaminationResultDTO annualResult =
                buildExaminationResult(annual, marks);

        List<FinalSubjectResultDTO> finalSubjects =
                buildFinalSubjects(midResult, annualResult);

        // Weight the overall examination percentages.
        double finalPercentage = round(
                midResult.getPercentage() * MID_TERM_WEIGHT
                        + annualResult.getPercentage() * ANNUAL_WEIGHT
        );

        boolean allSubjectsPass = finalSubjects.stream()
                .allMatch(subject -> "PASS".equals(subject.getResult()));

        String finalResult = allSubjectsPass ? "PASS" : "FAIL";
        String finalGrade = calculateGrade(finalPercentage);

        String studentName =
                enrollment.getStudent().getFirstName()
                        + " "
                        + enrollment.getStudent().getLastName();

        // Preserve legacy fields as the Annual Examination result.
        ResultResponseDTO response = new ResultResponseDTO(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                studentName,
                enrollment.getSchoolClass().getId(),
                enrollment.getSchoolClass().getName(),
                enrollment.getSection().getId(),
                enrollment.getSection().getName(),
                enrollment.getAcademicYear(),
                annual.getId(),
                annual.getName(),
                annualResult.getTotalMaxMarks(),
                annualResult.getTotalObtainedMarks(),
                annualResult.getPercentage(),
                annualResult.getGrade(),
                annualResult.getResult(),
                annualResult.getSubjects()
        );

        response.setExaminationResults(
                List.of(midResult, annualResult)
        );
        response.setFinalPercentage(finalPercentage);
        response.setFinalGrade(finalGrade);
        response.setFinalResult(finalResult);
        response.setFinalSubjects(finalSubjects);

        return response;
    }

    private Examination findExam(
            List<Examination> exams,
            String expectedName) {

        return exams.stream()
                .filter(exam -> exam.getName() != null
                        && expectedName.equalsIgnoreCase(
                        exam.getName().trim()
                ))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        expectedName + " not found for this academic year."
                ));
    }

    private ExaminationResultDTO buildExaminationResult(
            Examination examination,
            List<StudentMarks> allMarks) {

        List<StudentMarks> examMarks = allMarks.stream()
                .filter(mark -> mark.getExaminationSubject() != null
                        && mark.getExaminationSubject().getExamination() != null
                        && examination.getId().equals(
                        mark.getExaminationSubject()
                                .getExamination().getId()
                ))
                .toList();

        if (examMarks.isEmpty()) {
            throw new RuntimeException(
                    "No marks found for " + examination.getName()
            );
        }

        List<SubjectResultDTO> subjects = new ArrayList<>();
        int totalMax = 0;
        int totalObtained = 0;
        boolean passed = true;

        for (StudentMarks mark : examMarks) {
            var examSubject = mark.getExaminationSubject();

            int maxMarks = examSubject.getMaxMarks();
            int passMarks = examSubject.getPassMarks();
            int obtained = mark.getObtainedMarks();

            if (maxMarks <= 0) {
                throw new IllegalStateException(
                        "Maximum marks must be greater than zero for "
                                + examSubject.getSubject().getName()
                );
            }

            if (obtained < 0 || obtained > maxMarks) {
                throw new IllegalStateException(
                        "Invalid marks for "
                                + examSubject.getSubject().getName()
                                + " in " + examination.getName()
                );
            }

            double percentage = (double) obtained / maxMarks * 100.0;
            String subjectResult = obtained >= passMarks ? "PASS" : "FAIL";

            if ("FAIL".equals(subjectResult)) {
                passed = false;
            }

            subjects.add(new SubjectResultDTO(
                    examSubject.getSubject().getId(),
                    examSubject.getSubject().getName(),
                    maxMarks,
                    passMarks,
                    obtained,
                    round(percentage),
                    calculateGrade(percentage),
                    subjectResult
            ));

            totalMax += maxMarks;
            totalObtained += obtained;
        }

        double percentage = totalMax > 0
                ? (double) totalObtained / totalMax * 100.0
                : 0.0;

        return new ExaminationResultDTO(
                examination.getId(),
                examination.getName(),
                totalMax,
                totalObtained,
                round(percentage),
                calculateGrade(percentage),
                passed ? "PASS" : "FAIL",
                subjects
        );
    }

    private List<FinalSubjectResultDTO> buildFinalSubjects(
            ExaminationResultDTO midResult,
            ExaminationResultDTO annualResult) {

        Map<Long, SubjectResultDTO> midBySubject =
                indexSubjects(midResult.getSubjects());

        Map<Long, SubjectResultDTO> annualBySubject =
                indexSubjects(annualResult.getSubjects());

        Set<Long> midIds = midBySubject.keySet();
        Set<Long> annualIds = annualBySubject.keySet();

        if (!midIds.equals(annualIds)) {
            throw new IllegalStateException(
                    "Mid Term and Annual examinations must contain the same "
                            + "subjects before a final result can be calculated."
            );
        }

        List<FinalSubjectResultDTO> results = new ArrayList<>();

        for (SubjectResultDTO mid : midResult.getSubjects()) {
            SubjectResultDTO annual = annualBySubject.get(mid.getSubjectId());

            double midPercentage = mid.getPercentage();
            double annualPercentage = annual.getPercentage();

            double finalPercentage = round(
                    midPercentage * MID_TERM_WEIGHT
                            + annualPercentage * ANNUAL_WEIGHT
            );

            // Apply the same weights to each exam's normalized pass threshold.
            double midPassPercentage =
                    (double) mid.getPassMarks() / mid.getMaxMarks() * 100.0;

            double annualPassPercentage =
                    (double) annual.getPassMarks() / annual.getMaxMarks() * 100.0;

            double requiredPassPercentage = round(
                    midPassPercentage * MID_TERM_WEIGHT
                            + annualPassPercentage * ANNUAL_WEIGHT
            );

            String subjectResult =
                    finalPercentage >= requiredPassPercentage ? "PASS" : "FAIL";

            results.add(new FinalSubjectResultDTO(
                    mid.getSubjectId(),
                    mid.getSubjectName(),
                    round(midPercentage),
                    round(annualPercentage),
                    finalPercentage,
                    requiredPassPercentage,
                    calculateGrade(finalPercentage),
                    subjectResult
            ));
        }

        return results;
    }

    private Map<Long, SubjectResultDTO> indexSubjects(
            List<SubjectResultDTO> subjects) {

        Map<Long, SubjectResultDTO> result = new HashMap<>();

        for (SubjectResultDTO subject : subjects) {
            if (result.put(subject.getSubjectId(), subject) != null) {
                throw new IllegalStateException(
                        "Duplicate subject found in examination results: "
                                + subject.getSubjectName()
                );
            }
        }

        return result;
    }

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B+";
        if (percentage >= 60) return "B";
        if (percentage >= 50) return "C";
        if (percentage >= 40) return "D";
        return "F";
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
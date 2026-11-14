package com.school.schoolmanagementsystem.result.dto;

import java.util.List;

public class ResultResponseDTO {

    private Long enrollmentId;

    private Long studentId;
    private String studentName;

    private Long classId;
    private String className;

    private Long sectionId;
    private String sectionName;

    private String academicYear;

    // Legacy single-examination fields
    private Long examinationId;
    private String examinationName;

    private Integer totalMaxMarks;
    private Integer totalObtainedMarks;

    private Double percentage;
    private String grade;
    private String result;

    private List<SubjectResultDTO> subjects;

    // Individual Mid Term and Annual examination results
    private List<ExaminationResultDTO> examinationResults;

    // Combined final result (Mid Term 20% + Annual 80%)
    private Double finalPercentage;
    private String finalGrade;
    private String finalResult;

    // Combined result for each subject
    private List<FinalSubjectResultDTO> finalSubjects;

    // Existing constructor - kept for backward compatibility
    public ResultResponseDTO(
            Long enrollmentId,
            Long studentId,
            String studentName,
            Long classId,
            String className,
            Long sectionId,
            String sectionName,
            String academicYear,
            Long examinationId,
            String examinationName,
            Integer totalMaxMarks,
            Integer totalObtainedMarks,
            Double percentage,
            String grade,
            String result,
            List<SubjectResultDTO> subjects) {

        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.classId = classId;
        this.className = className;
        this.sectionId = sectionId;
        this.sectionName = sectionName;
        this.academicYear = academicYear;
        this.examinationId = examinationId;
        this.examinationName = examinationName;
        this.totalMaxMarks = totalMaxMarks;
        this.totalObtainedMarks = totalObtainedMarks;
        this.percentage = percentage;
        this.grade = grade;
        this.result = result;
        this.subjects = subjects;
    }

    // Constructor including individual examination results
    public ResultResponseDTO(
            Long enrollmentId,
            Long studentId,
            String studentName,
            Long classId,
            String className,
            Long sectionId,
            String sectionName,
            String academicYear,
            Long examinationId,
            String examinationName,
            Integer totalMaxMarks,
            Integer totalObtainedMarks,
            Double percentage,
            String grade,
            String result,
            List<SubjectResultDTO> subjects,
            List<ExaminationResultDTO> examinationResults) {

        this(
                enrollmentId,
                studentId,
                studentName,
                classId,
                className,
                sectionId,
                sectionName,
                academicYear,
                examinationId,
                examinationName,
                totalMaxMarks,
                totalObtainedMarks,
                percentage,
                grade,
                result,
                subjects
        );

        this.examinationResults = examinationResults;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public Long getClassId() {
        return classId;
    }

    public String getClassName() {
        return className;
    }

    public Long getSectionId() {
        return sectionId;
    }

    public String getSectionName() {
        return sectionName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public Long getExaminationId() {
        return examinationId;
    }

    public String getExaminationName() {
        return examinationName;
    }

    public Integer getTotalMaxMarks() {
        return totalMaxMarks;
    }

    public Integer getTotalObtainedMarks() {
        return totalObtainedMarks;
    }

    public Double getPercentage() {
        return percentage;
    }

    public String getGrade() {
        return grade;
    }

    public String getResult() {
        return result;
    }

    public List<SubjectResultDTO> getSubjects() {
        return subjects;
    }

    public List<ExaminationResultDTO> getExaminationResults() {
        return examinationResults;
    }

    public Double getFinalPercentage() {
        return finalPercentage;
    }

    public String getFinalGrade() {
        return finalGrade;
    }

    public String getFinalResult() {
        return finalResult;
    }

    public List<FinalSubjectResultDTO> getFinalSubjects() {
        return finalSubjects;
    }

    public void setExaminationResults(
            List<ExaminationResultDTO> examinationResults) {
        this.examinationResults = examinationResults;
    }

    public void setFinalPercentage(Double finalPercentage) {
        this.finalPercentage = finalPercentage;
    }

    public void setFinalGrade(String finalGrade) {
        this.finalGrade = finalGrade;
    }

    public void setFinalResult(String finalResult) {
        this.finalResult = finalResult;
    }

    public void setFinalSubjects(
            List<FinalSubjectResultDTO> finalSubjects) {
        this.finalSubjects = finalSubjects;
    }
}

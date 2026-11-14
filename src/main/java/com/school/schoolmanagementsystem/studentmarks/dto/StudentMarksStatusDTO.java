
package com.school.schoolmanagementsystem.studentmarks.dto;

public class StudentMarksStatusDTO {

    private Long enrollmentId;
    private Long studentId;
    private String studentName;

    private Long classId;
    private String className;

    private Long sectionId;
    private String sectionName;

    private String academicYear;

    private Long examinationId;
    private String examinationName;

    private Long examinationSubjectId;
    private Long subjectId;
    private String subjectName;

    private Integer maxMarks;
    private Integer passMarks;
    private Integer obtainedMarks;
    private Double percentage;

    private String status;

    public StudentMarksStatusDTO(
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
            Long examinationSubjectId,
            Long subjectId,
            String subjectName,
            Integer maxMarks,
            Integer passMarks,
            Integer obtainedMarks,
            Double percentage,
            String status) {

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
        this.examinationSubjectId = examinationSubjectId;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.maxMarks = maxMarks;
        this.passMarks = passMarks;
        this.obtainedMarks = obtainedMarks;
        this.percentage = percentage;
        this.status = status;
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

    public Long getExaminationSubjectId() {
        return examinationSubjectId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public Integer getMaxMarks() {
        return maxMarks;
    }

    public Integer getPassMarks() {
        return passMarks;
    }

    public Integer getObtainedMarks() {
        return obtainedMarks;
    }

    public Double getPercentage() {
        return percentage;
    }

    public String getStatus() {
        return status;
    }
}
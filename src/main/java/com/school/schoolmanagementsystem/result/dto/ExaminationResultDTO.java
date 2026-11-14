
package com.school.schoolmanagementsystem.result.dto;

import java.util.List;

public class ExaminationResultDTO {

    private Long examinationId;
    private String examinationName;

    private Integer totalMaxMarks;
    private Integer totalObtainedMarks;

    private Double percentage;
    private String grade;
    private String result;

    private List<SubjectResultDTO> subjects;

    public ExaminationResultDTO(
            Long examinationId,
            String examinationName,
            Integer totalMaxMarks,
            Integer totalObtainedMarks,
            Double percentage,
            String grade,
            String result,
            List<SubjectResultDTO> subjects) {

        this.examinationId = examinationId;
        this.examinationName = examinationName;
        this.totalMaxMarks = totalMaxMarks;
        this.totalObtainedMarks = totalObtainedMarks;
        this.percentage = percentage;
        this.grade = grade;
        this.result = result;
        this.subjects = subjects;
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
}
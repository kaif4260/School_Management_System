
package com.school.schoolmanagementsystem.result.dto;

public class FinalSubjectResultDTO {

    private Long subjectId;
    private String subjectName;

    private Double midTermPercentage;
    private Double annualPercentage;
    private Double finalPercentage;

    private Double requiredPassPercentage;
    private String grade;
    private String result;

    public FinalSubjectResultDTO(
            Long subjectId,
            String subjectName,
            Double midTermPercentage,
            Double annualPercentage,
            Double finalPercentage,
            Double requiredPassPercentage,
            String grade,
            String result) {

        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.midTermPercentage = midTermPercentage;
        this.annualPercentage = annualPercentage;
        this.finalPercentage = finalPercentage;
        this.requiredPassPercentage = requiredPassPercentage;
        this.grade = grade;
        this.result = result;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public Double getMidTermPercentage() {
        return midTermPercentage;
    }

    public Double getAnnualPercentage() {
        return annualPercentage;
    }

    public Double getFinalPercentage() {
        return finalPercentage;
    }

    public Double getRequiredPassPercentage() {
        return requiredPassPercentage;
    }

    public String getGrade() {
        return grade;
    }

    public String getResult() {
        return result;
    }
}
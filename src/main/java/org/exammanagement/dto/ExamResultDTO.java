package org.exammanagement.dto;

public class ExamResultDTO {
    private Long studentId;
    private Long examId;
    private int score;

    public ExamResultDTO() {
    }

    public ExamResultDTO(Long studentId, Long examId, int score) {
        this.studentId = studentId;
        this.examId = examId;
        this.score = score;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}

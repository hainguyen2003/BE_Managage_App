package org.exammanagement.dto;

import java.util.List;

public class QuestionDTO {
    private Long id;
    private Long examId;
    private String content;
    private boolean multipleChoice;
    private List<AnswerDTO> answers;
    private double score;

    public QuestionDTO() {}

    public QuestionDTO(Long id, Long examId, String content, boolean multipleChoice, List<AnswerDTO> answers) {
        this.id = id;
        this.examId = examId;
        this.content = content;
        this.multipleChoice = multipleChoice;
        this.answers = answers;
        this.score = 1.0; // mặc định
    }

    public QuestionDTO(Long id, Long examId, String content, boolean multipleChoice, List<AnswerDTO> answers, double score) {
        this.id = id;
        this.examId = examId;
        this.content = content;
        this.multipleChoice = multipleChoice;
        this.answers = answers;
        this.score = score;
    }

    // Getters
    public Long getId() { return id; }
    public Long getExamId() { return examId; }
    public String getContent() { return content; }
    public boolean isMultipleChoice() { return multipleChoice; }
    public List<AnswerDTO> getAnswers() { return answers; }
    public double getScore() { return score; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setExamId(Long examId) { this.examId = examId; }
    public void setContent(String content) { this.content = content; }
    public void setMultipleChoice(boolean multipleChoice) { this.multipleChoice = multipleChoice; }
    public void setAnswers(List<AnswerDTO> answers) { this.answers = answers; }
    public void setScore(double score) { this.score = score; }
}

package org.exammanagement.dto;

import org.exammanagement.model.enums.DifficultyLevel;

import java.util.List;

public class QuestionBankDTO {
    private Long id;
    private Long examId;
    private String content;
    private boolean multipleChoice;
    private double score;
    private DifficultyLevel difficulty;

    //  Dùng BankAnswerDTO thay vì AnswerDTO
    private List<BankAnswerDTO> answers;

    public QuestionBankDTO() {}

    public QuestionBankDTO(Long id, Long examId, String content, boolean multipleChoice,
                           double score, DifficultyLevel difficulty, List<BankAnswerDTO> answers) {
        this.id = id;
        this.examId = examId;
        this.content = content;
        this.multipleChoice = multipleChoice;
        this.score = score;
        this.difficulty = difficulty;
        this.answers = answers;
    }

    public Long getId() {
        return id;
    }

    public Long getExamId() {
        return examId;
    }

    public String getContent() {
        return content;
    }

    public boolean isMultipleChoice() {
        return multipleChoice;
    }

    public double getScore() {
        return score;
    }

    public DifficultyLevel getDifficulty() {
        return difficulty;
    }

    public List<BankAnswerDTO> getAnswers() {
        return answers;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setMultipleChoice(boolean multipleChoice) {
        this.multipleChoice = multipleChoice;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public void setDifficulty(DifficultyLevel difficulty) {
        this.difficulty = difficulty;
    }

    public void setAnswers(List<BankAnswerDTO> answers) {
        this.answers = answers;
    }
}

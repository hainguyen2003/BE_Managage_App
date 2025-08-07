package org.exammanagement.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BankSetQuestionDTO {
    private Long id;
    private String content;
    private boolean multipleChoice;
    private double score;
    private List<BankSetAnswerDTO> answers;

    public Long getId() {
        return id;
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

    public List<BankSetAnswerDTO> getAnswers() {
        return answers;
    }

    public void setId(Long id) {
        this.id = id;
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

    public void setAnswers(List<BankSetAnswerDTO> answers) {
        this.answers = answers;
    }
}
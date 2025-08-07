package org.exammanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BankSetAnswerDTO {
    private Long id;
    private String content;
    private boolean correct;

    public Long getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
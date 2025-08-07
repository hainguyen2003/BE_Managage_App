
package org.exammanagement.dto;

public class AnswerDTO {
    private Long id;
    private Long questionId;
    private String content;
    private boolean correct;

    public AnswerDTO() {}

    public AnswerDTO(Long id, Long questionId, String content, boolean correct) {
        this.id = id;
        this.questionId = questionId;
        this.content = content;
        this.correct = correct;
    }

    public AnswerDTO(String content, boolean correct) {
        this.content = content;
        this.correct = correct;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}

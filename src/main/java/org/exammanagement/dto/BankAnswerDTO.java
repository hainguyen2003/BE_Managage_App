package org.exammanagement.dto;

public class BankAnswerDTO {
    private Long id;
    private Long questionBankId;
    private String content;
    private boolean correct;

    public BankAnswerDTO() {}

    public BankAnswerDTO(Long id, Long questionBankId, String content, boolean correct) {
        this.id = id;
        this.questionBankId = questionBankId;
        this.content = content;
        this.correct = correct;
    }

    public BankAnswerDTO(String content, boolean correct) {
        this.content = content;
        this.correct = correct;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getQuestionBankId() { return questionBankId; }
    public void setQuestionBankId(Long questionBankId) { this.questionBankId = questionBankId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}

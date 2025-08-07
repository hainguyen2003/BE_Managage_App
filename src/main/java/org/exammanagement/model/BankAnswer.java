package org.exammanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "bank_answers")
public class BankAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Liên kết đến QuestionBank
    @ManyToOne
    @JoinColumn(name = "question_bank_id", nullable = false)
    @JsonIgnore
    private QuestionBank questionBank;

    private String content;

    @Column(name = "is_correct")
    private boolean correct;

    public BankAnswer() {}

    public BankAnswer(Long id, QuestionBank questionBank, String content, boolean correct) {
        this.id = id;
        this.questionBank = questionBank;
        this.content = content;
        this.correct = correct;
    }

    // ==== Getters & Setters ====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public QuestionBank getQuestionBank() {
        return questionBank;
    }

    public void setQuestionBank(QuestionBank questionBank) {
        this.questionBank = questionBank;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}

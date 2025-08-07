package org.exammanagement.model;

import jakarta.persistence.*;

@Entity
@Table(name = "bank_set_answer")
public class BankSetAnswer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private BankSetQuestion question;

    private String content;

    @Column(name = "is_correct")
    private boolean correct;

    public Long getId() {
        return id;
    }

    public BankSetQuestion getQuestion() {
        return question;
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

    public void setQuestion(BankSetQuestion question) {
        this.question = question;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}

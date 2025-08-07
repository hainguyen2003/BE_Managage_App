package org.exammanagement.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bank_set_question")
public class BankSetQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "question_set_id")
    private BankQuestionSet questionSet;

    private String content;
    private boolean multipleChoice;
    private double score;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BankSetAnswer> answers = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public BankQuestionSet getQuestionSet() {
        return questionSet;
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

    public List<BankSetAnswer> getAnswers() {
        return answers;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setQuestionSet(BankQuestionSet questionSet) {
        this.questionSet = questionSet;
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

    public void setAnswers(List<BankSetAnswer> answers) {
        this.answers = answers;
    }
}

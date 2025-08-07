package org.exammanagement.model;

import jakarta.persistence.*;
import org.exammanagement.model.enums.DifficultyLevel;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "question_bank")
public class QuestionBank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(columnDefinition = "TEXT") //
    private String content;

    private boolean multipleChoice;

    private double score = 1.0;

    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficulty;

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Exam exam;

    @OneToMany(mappedBy = "questionBank", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BankAnswer> answers = new ArrayList<>();

    // ==== Getters & Setters ====

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getContent() { return content; }

    public void setContent(String content) { this.content = content; }

    public boolean isMultipleChoice() { return multipleChoice; }

    public void setMultipleChoice(boolean multipleChoice) { this.multipleChoice = multipleChoice; }

    public double getScore() { return score; }

    public void setScore(double score) { this.score = score; }

    public DifficultyLevel getDifficulty() { return difficulty; }

    public void setDifficulty(DifficultyLevel difficulty) { this.difficulty = difficulty; }

    public Exam getExam() { return exam; }

    public void setExam(Exam exam) { this.exam = exam; }

    public List<BankAnswer> getAnswers() { return answers; }

    public void setAnswers(List<BankAnswer> answers) {
        this.answers = answers;
        for (BankAnswer answer : answers) {
            answer.setQuestionBank(this);
        }
    }
}

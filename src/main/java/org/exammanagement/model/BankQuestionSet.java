package org.exammanagement.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bank_question_set")
public class BankQuestionSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    private Boolean enabled = false;
    private Boolean approved = false;

    private LocalDateTime lastUsedAt;
    private Integer duration;

    @OneToMany(mappedBy = "questionSet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BankSetQuestion> questions = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public List<BankSetQuestion> getQuestions() {
        return questions;
    }

    public Integer getDuration() {
        return duration;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public Boolean getApproved() {
        return approved;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public Exam getExam() {
        return exam;
    }

    public String getName() {
        return name;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public void setQuestions(List<BankSetQuestion> questions) {
        this.questions = questions;
    }
}


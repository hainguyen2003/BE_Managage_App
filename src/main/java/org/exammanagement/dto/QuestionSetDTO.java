package org.exammanagement.dto;

import java.time.LocalDateTime;

public class QuestionSetDTO {
    private Long id;
    private String name;
    private Long examId;
    private int questionCount;
    private Integer duration;


    private boolean enabled;
    private LocalDateTime lastUsedAt;

    public QuestionSetDTO() {}


    public QuestionSetDTO(Long id, String name, Long examId, int questionCount, Integer duration) {
        this.id = id;
        this.name = name;
        this.examId = examId;
        this.questionCount = questionCount;
        this.duration = duration;
    }

    public QuestionSetDTO(Long id, String name, boolean enabled, LocalDateTime lastUsedAt) {
        this.id = id;
        this.name = name;
        this.enabled = enabled;
        this.lastUsedAt = lastUsedAt;
    }


    // Full Getters & Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }
    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

}

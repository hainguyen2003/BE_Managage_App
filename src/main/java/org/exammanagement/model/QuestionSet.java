    package org.exammanagement.model;

    import jakarta.persistence.*;

    import java.time.LocalDateTime;
    import java.util.ArrayList;
    import java.util.List;

    @Entity
    @Table(name = "question_sets")
    public class QuestionSet {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String name; // "De A", "File_1.xlsx"

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "exam_id", nullable = false)
        private Exam exam;
        @Column(name = "enabled")
        private Boolean enabled = false;
        @Column(name = "duration")
        private Integer duration;



        @Column(name = "last_used_at")
        private LocalDateTime lastUsedAt;
        @Column(name = "approved")
        private Boolean approved = false;



        @OneToMany(mappedBy = "questionSet", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<Question> questions = new ArrayList<>();


        public QuestionSet() {}

        public QuestionSet(String name, Exam exam) {
            this.name = name;
            this.exam = exam;
        }
        public QuestionSet(Long id) {
            this.id = id;
        }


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

        public Exam getExam() {
            return exam;
        }

        public void setExam(Exam exam) {
            this.exam = exam;
        }

        public List<Question> getQuestions() {
            return questions;
        }

        public void setQuestions(List<Question> questions) {
            this.questions = questions;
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

        public Boolean getApproved() {
            return approved;
        }

        public Boolean getEnabled() {
            return enabled;
        }

        public void setApproved(Boolean approved) {
            this.approved = approved;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }
    }

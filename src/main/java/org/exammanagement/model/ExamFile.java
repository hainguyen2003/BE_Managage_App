package org.exammanagement.model;

import jakarta.persistence.*;

@Entity
@Table(name = "exam_files")
public class ExamFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Column(name = "file_name", nullable = false)
    private String fileName;


    public ExamFile() {}

    public ExamFile(Exam exam, String fileName) {
        this.exam = exam;
        this.fileName = fileName;
    }

    public Long getId() {
        return id;
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}

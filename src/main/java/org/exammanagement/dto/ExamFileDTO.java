package org.exammanagement.dto;

import java.time.LocalDateTime;

public class ExamFileDTO {
    private Long examId;
    private String fileName;
    private LocalDateTime uploadTime;

    public ExamFileDTO(Long examId, String fileName, LocalDateTime uploadTime) {
        this.examId = examId;
        this.fileName = fileName;
        this.uploadTime = uploadTime;
    }

    // Getter & Setter
    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public LocalDateTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }
}

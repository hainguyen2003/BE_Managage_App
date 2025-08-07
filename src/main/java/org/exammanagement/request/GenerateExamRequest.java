package org.exammanagement.request;

import lombok.Data;

@Data
public class GenerateExamRequest {
    private Long examId;
    private String name;
    private int totalQuestions;
    private int duration;
    private int easyPercent;
    private int mediumPercent;
    private int hardPercent;
}

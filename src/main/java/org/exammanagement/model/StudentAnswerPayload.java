package org.exammanagement.model;

import org.exammanagement.dto.ResultSessionDTO;
import java.util.List;

public class StudentAnswerPayload {

    private ResultSessionDTO summary;
    private List<StudentAnswerFile> answers;
    private List<SessionReportEntry> report;

    public StudentAnswerPayload() {}

    public StudentAnswerPayload(ResultSessionDTO summary, List<StudentAnswerFile> answers) {
        this.summary = summary;
        this.answers = answers;
    }

    public ResultSessionDTO getSummary() {
        return summary;
    }

    public void setSummary(ResultSessionDTO summary) {
        this.summary = summary;
    }

    public List<StudentAnswerFile> getAnswers() {
        return answers;
    }

    public void setAnswers(List<StudentAnswerFile> answers) {
        this.answers = answers;
    }

    public List<SessionReportEntry> getReport() {
        return report;
    }

    public void setReport(List<SessionReportEntry> report) {
        this.report = report;
    }
}

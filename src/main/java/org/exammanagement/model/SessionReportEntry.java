package org.exammanagement.model;

import java.util.List;

public class SessionReportEntry {

    private String studentId;
    private String name;
    private String note;
    private List<String> logs;

    public SessionReportEntry() {
    }

    public SessionReportEntry(String studentId, String name, String note, List<String> logs) {
        this.studentId = studentId;
        this.name = name;
        this.note = note;
        this.logs = logs;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public List<String> getLogs() {
        return logs;
    }

    public void setLogs(List<String> logs) {
        this.logs = logs;
    }
}

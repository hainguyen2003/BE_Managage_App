package org.exammanagement.dto;

import java.util.List;

public class ResultSessionDTO {
    private long sessionId;
    private String sessionCode;
    private String subject;
    private String date;
    private List<StudentScoreDTO> students;

    public ResultSessionDTO() {}

    public ResultSessionDTO(long sessionId, String sessionCode, String subject, String date, List<StudentScoreDTO> students) {
        this.sessionId = sessionId;
        this.sessionCode = sessionCode;
        this.subject = subject;
        this.date = date;
        this.students = students;
    }

    public long getSessionId() { return sessionId; }
    public void setSessionId(long sessionId) { this.sessionId = sessionId; }

    public String getSessionCode() { return sessionCode; }
    public void setSessionCode(String sessionCode) { this.sessionCode = sessionCode; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public List<StudentScoreDTO> getStudents() { return students; }
    public void setStudents(List<StudentScoreDTO> students) { this.students = students; }
}

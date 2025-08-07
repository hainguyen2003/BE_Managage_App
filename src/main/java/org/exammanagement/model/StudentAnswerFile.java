package org.exammanagement.model;

import java.util.Map;

public class StudentAnswerFile {
    private String filename;
    private Map<String, Object> content;

    public StudentAnswerFile() {}

    public StudentAnswerFile(String filename, Map<String, Object> content) {
        this.filename = filename;
        this.content = content;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Map<String, Object> getContent() {
        return content;
    }

    public void setContent(Map<String, Object> content) {
        this.content = content;
    }
}

package org.exammanagement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.exammanagement.dto.ResultSessionDTO;
import org.exammanagement.model.Exam;
import org.exammanagement.model.ResultFile;
import org.exammanagement.model.StudentAnswerFile;
import org.exammanagement.model.StudentAnswerPayload;
import org.exammanagement.repository.ExamRepository;
import org.exammanagement.repository.ResultFileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResultFileService {

    private static final String RESULT_DIR = "uploads/result-json/";

    @Autowired
    private ResultFileRepository resultFileRepository;

    @Autowired
    private ExamRepository examRepository;

    public String importSessionResultFile(MultipartFile file) throws IOException {
        Path dir = Paths.get(RESULT_DIR);
        if (!Files.exists(dir)) Files.createDirectories(dir);

        Path filePath = dir.resolve(file.getOriginalFilename());
        Files.write(filePath, file.getBytes());

        ObjectMapper mapper = new ObjectMapper();
        ResultSessionDTO session = mapper.readValue(filePath.toFile(), ResultSessionDTO.class);

        Exam exam = examRepository.findAll().stream()
                .filter(e -> e.getName().equalsIgnoreCase(session.getSubject()) ||
                        e.getDescription().equalsIgnoreCase(session.getSubject()))
                .findFirst().orElse(null);

        ResultFile resultFile = new ResultFile();
        resultFile.setFileName(file.getOriginalFilename());
        resultFile.setExam(exam);
        resultFile.setUploadTime(LocalDateTime.now());
        resultFileRepository.save(resultFile);

        StringBuilder summary = new StringBuilder("📥 Ca thi: " + session.getSessionCode() + " | Môn: " + session.getSubject() + "\n");
        for (var student : session.getStudents()) {
            summary.append(" - ").append(student.getStudentId())
                    .append(" (").append(student.getName()).append("): ")
                    .append(student.getScore()).append("\n");
        }

        return summary.toString();
    }

    public void saveFullSessionPackage(StudentAnswerPayload payload) throws IOException {
        String code = payload.getSummary().getSessionCode(); // ví dụ CNP01
        Path dir = Paths.get(RESULT_DIR, code);
        Files.createDirectories(dir);

        ObjectMapper mapper = new ObjectMapper();

        // Ghi result_summary.json
        Path summaryPath = dir.resolve("result_summary.json");
        mapper.writeValue(summaryPath.toFile(), payload.getSummary());

        Exam exam = examRepository.findAll().stream()
                .filter(e -> e.getName().equalsIgnoreCase(payload.getSummary().getSubject()) ||
                        e.getDescription().equalsIgnoreCase(payload.getSummary().getSubject()))
                .findFirst().orElse(null);

        // Ghi các file bài làm
        for (StudentAnswerFile file : payload.getAnswers()) {
            if (file.getFilename() != null && !file.getFilename().isBlank()) {
                Path filePath = dir.resolve(file.getFilename());
                mapper.writeValue(filePath.toFile(), file.getContent());

                //  Ghi vào DB từng file bài làm
                ResultFile resultFile = new ResultFile();
                resultFile.setFileName("result-json/" + code + "/" + file.getFilename());
                resultFile.setExam(exam);
                resultFile.setUploadTime(LocalDateTime.now());
                resultFileRepository.save(resultFile);
            }
        }

        // Ghi file báo cáo nếu có
        if (payload.getReport() != null && !payload.getReport().isEmpty()) {
            Path reportPath = dir.resolve("session_" + code + "_report.json");
            mapper.writeValue(reportPath.toFile(), payload.getReport());

            //  Lưu file báo cáo vào DB
            ResultFile reportFile = new ResultFile();
            reportFile.setFileName("result-json/" + code + "/session_" + code + "_report.json");
            reportFile.setExam(exam);
            reportFile.setUploadTime(LocalDateTime.now());
            resultFileRepository.save(reportFile);
        }
    }

    public void saveUploadedFiles(List<MultipartFile> files, String sessionCode) throws IOException {
        Path dir = Paths.get(RESULT_DIR, sessionCode);
        Files.createDirectories(dir);

        Exam exam = examRepository.findAll().stream()
                .filter(e -> sessionCode.toLowerCase().contains(e.getName().toLowerCase()))
                .findFirst().orElse(null);

        for (MultipartFile file : files) {
            Path filePath = dir.resolve(file.getOriginalFilename());
            Files.write(filePath, file.getBytes(), StandardOpenOption.CREATE);

            // Lưu file vào DB
            ResultFile resultFile = new ResultFile();
            resultFile.setFileName("result-json/" + sessionCode + "/" + file.getOriginalFilename());
            resultFile.setExam(exam);
            resultFile.setUploadTime(LocalDateTime.now());
            resultFileRepository.save(resultFile);
        }
    }

    public List<String> listUploadedFiles() {
        File folder = new File(RESULT_DIR);
        if (!folder.exists() || !folder.isDirectory()) return List.of();

        return Arrays.stream(folder.listFiles((dir, name) -> name.endsWith(".json")))
                .map(File::getName)
                .collect(Collectors.toList());
    }

    public ResultSessionDTO readResultFile(String fileName) throws IOException {
        Path filePath = Paths.get("uploads", fileName);
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(filePath.toFile(), ResultSessionDTO.class);
    }


    public List<ResultFile> getAllUploadedFiles() {
        return resultFileRepository.findAll();
    }

    public Object readAnyJsonFile(String fileName) throws IOException {
        Path filePath = Paths.get("uploads", "result-json", fileName);
        if (!Files.exists(filePath)) {
            throw new IOException("File không tồn tại: " + fileName);
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(filePath.toFile(), Object.class); // không ép kiểu
    }


}

package org.exammanagement.service;

import org.exammanagement.model.Exam;
import org.exammanagement.model.ExamFile;
import org.exammanagement.repository.ExamFileRepository;
import org.exammanagement.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FileStorageService {

    private static final String FILE_DIRECTORY = "uploads/";

    @Autowired
    private ExamFileRepository examFileRepository;

    @Autowired
    private ExamRepository examRepository;

    // save file
    public String saveFile(MultipartFile file, Long examId) throws IOException {
        Path directory = Paths.get(FILE_DIRECTORY);
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }

        // ktr Exam tồn tại
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));

        // save tt
        String fileName = "exam_" + examId + "_" + file.getOriginalFilename();
        Path filePath = directory.resolve(fileName);
        Files.write(filePath, file.getBytes());

        ExamFile examFile = new ExamFile();
        examFile.setExam(exam);
        examFile.setFileName(fileName);
        examFileRepository.save(examFile);

        return filePath.toString();
    }

    // Tải file
    public byte[] loadFile(Long examId, String fileName) throws IOException {
        Path filePath = Paths.get(FILE_DIRECTORY, fileName);
        return Files.readAllBytes(filePath);
    }

    // all file đta
    public List<String> getAllUploadedFiles() {
        File folder = new File(FILE_DIRECTORY);
        if (!folder.exists() || !folder.isDirectory()) {
            return List.of();
        }

        return Arrays.stream(folder.listFiles())
                .map(File::getName)
                .collect(Collectors.toList());
    }

    // ds file Exam
    public List<String> getFilesByExam(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));

        return examFileRepository.findByExam(exam).stream()
                .map(ExamFile::getFileName)
                .collect(Collectors.toList());
    }
}

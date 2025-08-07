package org.exammanagement.controller;

import org.exammanagement.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileStorageController {

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload/{examId}")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file, @PathVariable Long examId) throws IOException {
        String filePath = fileStorageService.saveFile(file, examId);
        return ResponseEntity.ok("File uploaded: " + filePath);
    }

    @GetMapping("/download/{examId}/{fileName}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long examId, @PathVariable String fileName) throws IOException {
        return ResponseEntity.ok(fileStorageService.loadFile(examId, fileName));
    }

    // ds file tải lên
    @GetMapping("/list")
    public ResponseEntity<List<String>> listAllExamFiles() {
        return ResponseEntity.ok(fileStorageService.getAllUploadedFiles());
    }
}

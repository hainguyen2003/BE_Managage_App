package org.exammanagement.controller;

import org.exammanagement.service.QuestionImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questions/import")
public class QuestionImportController {

    @Autowired
    private QuestionImportService questionImportService;

    // Upload + Import (1) file
    @PostMapping("/upload/{examId}")
    public ResponseEntity<String> uploadAndImportExcel(
            @PathVariable Long examId,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            Map<String, Object> result = questionImportService.importCombinedExcel(file, examId);
            if ((boolean) result.getOrDefault("skipped", false)) {
                return ResponseEntity.ok("⚠️ Bộ đề '" + result.get("name") + "' đã tồn tại, bỏ qua.");
            }
            return ResponseEntity.ok("✅ Đã cập nhật " + result.get("imported") + " câu hỏi từ file '" + file.getOriginalFilename() + "'");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Lỗi upload: " + e.getMessage());
        }
    }

    // Upload nhiều file (n bộ đề)
    @PostMapping("/upload-multi/{examId}")
    public ResponseEntity<String> uploadMultipleFiles(
            @PathVariable Long examId,
            @RequestParam("files") List<MultipartFile> files
    ) {
        int totalCount = 0;
        StringBuilder log = new StringBuilder(" Kết quả cập nhật:\n");

        for (MultipartFile file : files) {
            try {
                Map<String, Object> result = questionImportService.importCombinedExcel(file, examId);
                if ((boolean) result.getOrDefault("skipped", false)) {
                    log.append(" - ").append(result.get("name")).append(": ⚠️ Đã tồn tại, bỏ qua\n");
                } else {
                    int count = (int) result.getOrDefault("imported", 0);
                    totalCount += count;
                    log.append(" - ").append(result.get("name")).append(": ✅ ").append(count).append(" câu\n");
                }
            } catch (Exception e) {
                log.append(" - ").append(file.getOriginalFilename()).append(": ❌ ").append(e.getMessage()).append("\n");
            }
        }

        log.append("==> Tổng số câu hỏi mới: ").append(totalCount);
        return ResponseEntity.ok(log.toString());
    }

    // Xem trước nội dung file (log ra console)
    @PostMapping("/preview/{examId}")
    public ResponseEntity<String> preview(
            @PathVariable Long examId,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            questionImportService.previewQuestions(file, examId);
            return ResponseEntity.ok("✅ Đã preview file: " + file.getOriginalFilename() + " trên console");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Lỗi preview: " + e.getMessage());
        }
    }

    // Xoá toàn bộ câu hỏi trong kỳ thi
    @DeleteMapping("/reset/{examId}")
    public ResponseEntity<String> reset(@PathVariable Long examId) {
        int deleted = questionImportService.deleteQuestionsByExamId(examId);
        return ResponseEntity.ok("🗑️ Đã xoá " + deleted + " câu hỏi của kỳ thi " + examId);
    }
}

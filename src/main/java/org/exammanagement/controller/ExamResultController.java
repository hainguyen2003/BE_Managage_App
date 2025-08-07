//
package org.exammanagement.controller;

import org.exammanagement.dto.ExamResultDTO;
import org.exammanagement.dto.ResultSessionDTO;
import org.exammanagement.service.ExamResultService;
import org.exammanagement.service.ResultFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/exam-results")
public class ExamResultController {

    @Autowired
    private ExamResultService examResultService;

    @Autowired
    private ResultFileService resultFileService;

    //  Ds kquả --> kthi
    @GetMapping("/{examId}")
    public ResponseEntity<List<ExamResultDTO>> getExamResults(@PathVariable Long examId) {
        return ResponseEntity.ok(examResultService.getExamResults(examId));
    }

    //  Kquả --> sv
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<ExamResultDTO>> getExamResultsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(examResultService.getResultsByStudentId(studentId));
    }

    // Kquả sv -->kthi
    @GetMapping("/student/{studentId}/exam/{examId}")
    public ResponseEntity<ExamResultDTO> getResultByStudentAndExam(@PathVariable Long studentId, @PathVariable Long examId) {
        return ResponseEntity.ok(examResultService.getResultByStudentAndExam(studentId, examId));
    }

    //  read nd file kq(JSON)
    @GetMapping("/from-file/{fileName}")
    public ResponseEntity<ResultSessionDTO> getResultFromFile(@PathVariable String fileName) {
        try {
            ResultSessionDTO session = resultFileService.readResultFile(fileName);
            return ResponseEntity.ok(session);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // Import điểm --> file .json --> DB
    @PostMapping("/import-file")
    public ResponseEntity<String> importFromFile(@RequestParam String fileName) {
        try {
            examResultService.importResultsFromFile(fileName);
            return ResponseEntity.ok("✅ Đã import kết quả từ file: " + fileName);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Lỗi khi import: " + e.getMessage());
        }
    }
}

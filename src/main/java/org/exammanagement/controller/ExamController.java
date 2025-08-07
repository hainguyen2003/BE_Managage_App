package org.exammanagement.controller;

import org.exammanagement.dto.ExamDTO;
import org.exammanagement.response.BaseItemResponse;
import org.exammanagement.response.BaseListResponse;
import org.exammanagement.response.BaseResponse;
import org.exammanagement.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    @Autowired
    private ExamService examService;

    // Lấy danh sách tất cả kỳ thi
    @GetMapping
    public ResponseEntity<BaseListResponse<ExamDTO>> getAllExams() {
        List<ExamDTO> exams = examService.getAllExams();
        return ResponseEntity.ok(BaseResponse.successList(exams, exams.size()));
    }

    // Lấy kỳ thi theo ID
    @GetMapping("/{examId}")
    public ResponseEntity<BaseItemResponse<ExamDTO>> getExamById(@PathVariable Long examId) {
        ExamDTO exam = examService.getExamById(examId);
        return ResponseEntity.ok(BaseResponse.successData(exam));
    }

    // Tạo mới kỳ thi
    @PostMapping
    public ResponseEntity<BaseItemResponse<ExamDTO>> createExam(@RequestBody ExamDTO examDTO) {
        ExamDTO saved = examService.createExam(examDTO);
        return ResponseEntity.ok(BaseResponse.successData(saved));
    }

    // Cập nhật kỳ thi
    @PutMapping("/{examId}")
    public ResponseEntity<BaseItemResponse<ExamDTO>> updateExam(@PathVariable Long examId,
                                                                @RequestBody ExamDTO updated) {
        ExamDTO updatedExam = examService.updateExam(examId, updated);
        return ResponseEntity.ok(BaseResponse.successData(updatedExam));
    }

    // Xoá kỳ thi
    @DeleteMapping("/{examId}")
    public ResponseEntity<BaseResponse> deleteExam(@PathVariable Long examId) {
        examService.deleteExam(examId);
        return ResponseEntity.ok(BaseResponse.successMessage("Deleted successfully"));
    }

    // Lấy danh sách kỳ thi đang hoạt động
    @GetMapping("/active")
    public ResponseEntity<BaseListResponse<ExamDTO>> getActiveExams() {
        List<ExamDTO> activeExams = examService.getActiveExams();
        return ResponseEntity.ok(BaseResponse.successList(activeExams, activeExams.size()));
    }
}

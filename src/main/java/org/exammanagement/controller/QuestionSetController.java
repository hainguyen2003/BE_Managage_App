package org.exammanagement.controller;

import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.dto.QuestionDTO;
import org.exammanagement.dto.QuestionSetDTO;
import org.exammanagement.model.QuestionSet;
import org.exammanagement.service.JsonExportService;
import org.exammanagement.service.QuestionSetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/question-sets")
public class QuestionSetController {

    @Autowired
    private QuestionSetService questionSetService;

    @Autowired
    private JsonExportService jsonExportService; // Inject JSON Export Service

    // Lấy danh sách tất cả bộ đề trong một kỳ thi
    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<QuestionSetDTO>> getQuestionSetsByExam(@PathVariable Long examId) {
        return ResponseEntity.ok(questionSetService.getByExam(examId));
    }

    // Lấy thông tin chi tiết một bộ đề
    @GetMapping("/{setId}")
    public ResponseEntity<QuestionSetDTO> getQuestionSetById(@PathVariable Long setId) {
        return ResponseEntity.ok(questionSetService.getById(setId));
    }

    // Xoá một bộ đề
    @DeleteMapping("/{setId}")
    public ResponseEntity<String> deleteQuestionSet(@PathVariable Long setId) {
        questionSetService.deleteById(setId);
        return ResponseEntity.ok("🗑️ Đã xóa bộ đề có ID: " + setId);
    }

    //  Xuất bộ đề dưới dạng JSON (file)
    @GetMapping("/{setId}/export")
    public ResponseEntity<ByteArrayResource> exportQuestionSetAsJson(@PathVariable Long setId) {
        ByteArrayResource jsonFile = jsonExportService.exportQuestionSetToJson(setId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bo_de_" + setId + ".json")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(jsonFile);
    }

    //  Xuất JSON thô cho frontend
    @GetMapping("/{setId}/export-json")
    public ResponseEntity<List<QuestionDTO>> exportJsonRaw(@PathVariable Long setId) {
        List<QuestionDTO> questions = questionSetService.getQuestionDTOs(setId);
        return ResponseEntity.ok(questions);
    }

    //  Tải template mẫu Excel đề thi
    @GetMapping("/template")
    public ResponseEntity<ByteArrayResource> downloadTemplate() {
        ByteArrayResource template = questionSetService.generateSampleTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=mau_de.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(template);
    }

    //  Cập nhật trạng thái enable/disable
    @PutMapping("/{setId}/enable")
    public ResponseEntity<String> updateEnabledFlag(@PathVariable Long setId, @RequestParam boolean enabled) {
        questionSetService.updateEnabled(setId, enabled);
        return ResponseEntity.ok("✅ Đã cập nhật trạng thái khả dụng.");
    }

    //  Ghi nhận bộ đề đã được sử dụng
    @PutMapping("/{setId}/mark-used")
    public ResponseEntity<String> markUsed(@PathVariable Long setId) {
        questionSetService.markAsUsed(setId);
        return ResponseEntity.ok("✅ Đã ghi nhận sử dụng gần nhất.");
    }

    //  Lấy danh sách bộ đề đã được bật
    @GetMapping("/enabled/exam/{examId}")
    public ResponseEntity<List<QuestionSetDTO>> getEnabledSets(@PathVariable Long examId) {
        return ResponseEntity.ok(questionSetService.getEnabledByExam(examId));
    }

    //  Cập nhật thời gian thi (duration) cho bộ đề
    @PutMapping("/{setId}/duration")
    public ResponseEntity<String> updateDuration(@PathVariable Long setId, @RequestBody Map<String, Integer> body) {
        Integer duration = body.get("duration");
        if (duration == null || duration <= 0) {
            return ResponseEntity.badRequest().body("❌ Thời gian không hợp lệ.");
        }
        questionSetService.updateDuration(setId, duration);
        return ResponseEntity.ok("✅ Đã cập nhật thời gian thi.");
    }

    @PostMapping("/check-duplicate")
    public ResponseEntity<String> checkDuplicate(@RequestBody Map<String, Object> request) {
        try {
            Long examId = Long.parseLong(request.get("examId").toString());
            String name = request.get("name").toString();

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> questionList = (List<Map<String, Object>>) request.get("questions");
            List<QuestionDTO> questions = questionList.stream().map(q -> {
                List<Map<String, Object>> answersMap = (List<Map<String, Object>>) q.get("answers");
                List<AnswerDTO> answers = answersMap.stream().map(a ->
                        new AnswerDTO(null, null,
                                a.get("content").toString(),
                                Boolean.parseBoolean(a.get("correct").toString()))
                ).toList();
                return new QuestionDTO(null, examId, q.get("content").toString(),
                        Boolean.parseBoolean(q.get("multipleChoice").toString()),
                        answers,
                        Double.parseDouble(q.get("score").toString()));
            }).toList();

            boolean isDup = questionSetService.isDuplicateQuestionSet(name, questions, examId);
            if (isDup) {
                return ResponseEntity.badRequest().body("❌ Bộ đề bị trùng tên hoặc trùng nội dung với đề đã có.");
            }
            return ResponseEntity.ok("✅ Không bị trùng.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Dữ liệu không hợp lệ: " + e.getMessage());
        }
    }
    //cập nhật chỉnh sửa
    @PutMapping("/{setId}/update-questions")
    public ResponseEntity<String> updateQuestionSetContent(
            @PathVariable Long setId,
            @RequestBody List<QuestionDTO> updatedQuestions) {
        try {
            questionSetService.updateQuestionsInSet(setId, updatedQuestions);
            return ResponseEntity.ok("✅ Đã cập nhật nội dung bộ đề.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Lỗi cập nhật: " + e.getMessage());
        }
    }
    @PutMapping("/{setId}/approve")
    public ResponseEntity<String> approveQuestionSet(@PathVariable Long setId) {
        QuestionSet set = questionSetService.approveSet(setId);
        return ResponseEntity.ok("✅ Đã duyệt đề: " + set.getName());
    }
    // duyệt đề
    @GetMapping("/{setId}/export-json-file")
    public ResponseEntity<ByteArrayResource> exportJson(@PathVariable Long setId) {
        ByteArrayResource resource = jsonExportService.exportQuestionSetToJson(setId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bo_de_" + setId + ".json")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
    @GetMapping("/{setId}/export-excel")
    public ResponseEntity<ByteArrayResource> exportExcel(@PathVariable Long setId) {
        ByteArrayResource file = questionSetService.exportToExcel(setId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bo_de_" + setId + ".xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file);
    }




}

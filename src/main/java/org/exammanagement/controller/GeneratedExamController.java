package org.exammanagement.controller;

import lombok.RequiredArgsConstructor;
import org.exammanagement.model.QuestionSet;
import org.exammanagement.request.GenerateExamRequest;
import org.exammanagement.service.GeneratedExamService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/generated-exams")
@RequiredArgsConstructor
public class GeneratedExamController {

    private final GeneratedExamService generatedExamService;

    @PostMapping
    public ResponseEntity<String> generateExam(@RequestBody GenerateExamRequest request) {
        QuestionSet set = generatedExamService.generateExam(
                request.getExamId(),
                request.getName(),
                request.getTotalQuestions(),
                request.getDuration(),
                request.getEasyPercent(),
                request.getMediumPercent(),
                request.getHardPercent()
        );

        return ResponseEntity.ok("✅ Đã tạo đề: " + set.getName() + " (ID: " + set.getId() + ")");
    }
}

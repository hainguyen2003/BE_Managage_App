package org.exammanagement.controller;

import org.exammanagement.dto.QuestionBankDTO;
import org.exammanagement.service.QuestionBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question-bank")
public class QuestionBankController {

    @Autowired
    private QuestionBankService questionBankService;

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<QuestionBankDTO>> getByExam(@PathVariable Long examId) {
        return ResponseEntity.ok(questionBankService.getAllByExam(examId));
    }

    @PostMapping
    public ResponseEntity<QuestionBankDTO> create(@RequestBody QuestionBankDTO dto) {
        QuestionBankDTO created = questionBankService.createQuestion(dto);
        return ResponseEntity.ok(created);
    }

    //(Tuỳ chọn) Thêm nhiều câu hỏi 1 lần
    @PostMapping("/batch/{examId}")
    public ResponseEntity<List<QuestionBankDTO>> createBatch(@PathVariable Long examId,
                                                             @RequestBody List<QuestionBankDTO> dtoList) {
        return ResponseEntity.ok(questionBankService.createQuestions(examId, dtoList));
    }
}

package org.exammanagement.controller;

import org.exammanagement.dto.QuestionDTO;
import org.exammanagement.model.Question;
import org.exammanagement.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<QuestionDTO>> getQuestionsByExamId(@PathVariable Long examId) {
        return ResponseEntity.ok(questionService.getQuestionsByExamId(examId));
    }

    @PostMapping
    public ResponseEntity<Question> addQuestion(@RequestBody QuestionDTO questionDTO) {
        return ResponseEntity.ok(questionService.addQuestion(questionDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{setId}/export-json")
    public ResponseEntity<List<QuestionDTO>> exportJsonRaw(@PathVariable Long setId) {
        List<QuestionDTO> questions = questionService.getQuestionDTOs(setId);
        return ResponseEntity.ok(questions);
    }
    // file excel mẫu đề thi
    @GetMapping("/template")
    public ResponseEntity<ByteArrayResource> downloadTemplate() {
        ByteArrayResource template = questionService.generateSampleTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=mau_de.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(template);
    }
}

package org.exammanagement.controller;

import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.model.Answer;
import org.exammanagement.service.AnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {

    @Autowired
    private AnswerService answerService;

    @GetMapping("/question/{questionId}")
    public ResponseEntity<List<AnswerDTO>> getAnswersByQuestionId(@PathVariable Long questionId) {
        return ResponseEntity.ok(answerService.getAnswersByQuestionId(questionId));
    }

/** // không add  - delete lẻ
//    @PostMapping
//    public ResponseEntity<Answer> addAnswer(@RequestBody AnswerDTO answerDTO) {
//        return ResponseEntity.ok(answerService.addAnswer(answerDTO));
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteAnswer(@PathVariable Long id) {
//        answerService.deleteAnswer(id);
//        return ResponseEntity.noContent().build();
//    }**/
}

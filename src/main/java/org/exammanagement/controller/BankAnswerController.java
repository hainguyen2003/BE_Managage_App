package org.exammanagement.controller;

import org.exammanagement.dto.BankAnswerDTO;
import org.exammanagement.service.BankAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bank-answers")
public class BankAnswerController {

    @Autowired
    private BankAnswerService bankAnswerService;

    // Lấy danh sách đáp án theo questionBankId
    @GetMapping("/question-bank/{questionBankId}")
    public ResponseEntity<List<BankAnswerDTO>> getByQuestionBank(@PathVariable Long questionBankId) {
        return ResponseEntity.ok(bankAnswerService.getAnswersByQuestionBankId(questionBankId));
    }

    // Thêm một đáp án
    @PostMapping
    public ResponseEntity<BankAnswerDTO> addAnswer(@RequestBody BankAnswerDTO dto) {
        return ResponseEntity.ok(bankAnswerService.addAnswer(dto));
    }

    // Xoá một đáp án
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnswer(@PathVariable Long id) {
        bankAnswerService.deleteAnswer(id);
        return ResponseEntity.noContent().build();
    }
}

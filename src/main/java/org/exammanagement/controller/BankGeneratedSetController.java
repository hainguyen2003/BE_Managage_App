package org.exammanagement.controller;

import lombok.RequiredArgsConstructor;
import org.exammanagement.dto.BankQuestionSetDTO;
import org.exammanagement.service.BankGeneratedSetService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bank-generated-sets")
@RequiredArgsConstructor
public class BankGeneratedSetController {

    private final BankGeneratedSetService service;

    @PostMapping
    public ResponseEntity<BankQuestionSetDTO> create(@RequestBody Map<String, Object> body) {
        Long examId = Long.parseLong(body.get("examId").toString());
        String name = body.get("name").toString();
        Integer duration = (Integer) body.get("duration");
        List<Long> questionBankIds = ((List<?>) body.get("questionBankIds"))
                .stream().map(Object::toString).map(Long::parseLong).toList();
        return ResponseEntity.ok(service.createSetFromBank(examId, name, questionBankIds, duration));
    }

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<BankQuestionSetDTO>> getByExam(@PathVariable Long examId) {
        return ResponseEntity.ok(service.getSetsByExam(examId));
    }

    @GetMapping("/{setId}/export-json")
    public ResponseEntity<ByteArrayResource> exportJson(@PathVariable Long setId) {
        ByteArrayResource resource = service.exportJson(setId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bank_set_" + setId + ".json")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}

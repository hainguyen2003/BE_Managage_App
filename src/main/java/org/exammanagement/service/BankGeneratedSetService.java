package org.exammanagement.service;

import org.exammanagement.dto.BankQuestionSetDTO;
import org.springframework.core.io.ByteArrayResource;

import java.util.List;

public interface BankGeneratedSetService {
    BankQuestionSetDTO createSetFromBank(Long examId, String name, List<Long> bankQuestionIds, Integer duration);
    List<BankQuestionSetDTO> getSetsByExam(Long examId);
    ByteArrayResource exportJson(Long setId);
}

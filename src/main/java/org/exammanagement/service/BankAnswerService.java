package org.exammanagement.service;

import org.exammanagement.dto.BankAnswerDTO;

import java.util.List;

public interface BankAnswerService {
    List<BankAnswerDTO> getAnswersByQuestionBankId(Long questionBankId);
    BankAnswerDTO addAnswer(BankAnswerDTO dto);
    void deleteAnswer(Long id);
}

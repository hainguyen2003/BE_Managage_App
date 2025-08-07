package org.exammanagement.service;

import org.exammanagement.dto.BankAnswerDTO;
import org.exammanagement.model.BankAnswer;
import org.exammanagement.model.QuestionBank;
import org.exammanagement.repository.BankAnswerRepository;
import org.exammanagement.repository.QuestionBankRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BankAnswerServiceImpl implements BankAnswerService {

    @Autowired
    private BankAnswerRepository bankAnswerRepository;

    @Autowired
    private QuestionBankRepository questionBankRepository;

    @Override
    public List<BankAnswerDTO> getAnswersByQuestionBankId(Long questionBankId) {
        return bankAnswerRepository.findByQuestionBank_Id(questionBankId).stream()
                .map(a -> new BankAnswerDTO(
                        a.getId(),
                        a.getQuestionBank().getId(),
                        a.getContent(),
                        a.isCorrect()))
                .collect(Collectors.toList());
    }

    @Override
    public BankAnswerDTO addAnswer(BankAnswerDTO dto) {
        QuestionBank questionBank = questionBankRepository.findById(dto.getQuestionBankId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi ngân hàng"));

        BankAnswer answer = new BankAnswer();
        answer.setQuestionBank(questionBank);
        answer.setContent(dto.getContent());
        answer.setCorrect(dto.isCorrect());

        answer = bankAnswerRepository.save(answer);
        return new BankAnswerDTO(answer.getId(), questionBank.getId(), answer.getContent(), answer.isCorrect());
    }

    @Override
    public void deleteAnswer(Long id) {
        bankAnswerRepository.deleteById(id);
    }
}

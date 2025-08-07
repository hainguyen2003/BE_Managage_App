package org.exammanagement.service;

import org.exammanagement.dto.BankAnswerDTO;
import org.exammanagement.dto.QuestionBankDTO;
import org.exammanagement.model.BankAnswer;
import org.exammanagement.model.Exam;
import org.exammanagement.model.QuestionBank;
import org.exammanagement.repository.BankAnswerRepository;
import org.exammanagement.repository.ExamRepository;
import org.exammanagement.repository.QuestionBankRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionBankService {

    @Autowired
    private QuestionBankRepository questionBankRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private BankAnswerRepository bankAnswerRepository;

    public List<QuestionBankDTO> getAllByExam(Long examId) {
        return questionBankRepository.findByExam_Id(examId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public QuestionBankDTO createQuestion(QuestionBankDTO dto) {
        Exam exam = examRepository.findById(dto.getExamId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy môn thi"));

        QuestionBank qb = new QuestionBank();
        qb.setContent(dto.getContent());
        qb.setMultipleChoice(dto.isMultipleChoice());
        qb.setScore(dto.getScore());
        qb.setDifficulty(dto.getDifficulty());
        qb.setExam(exam);
        qb = questionBankRepository.save(qb); // save trước để lấy ID

        for (BankAnswerDTO adto : dto.getAnswers()) {
            BankAnswer a = new BankAnswer();
            a.setContent(adto.getContent());
            a.setCorrect(adto.isCorrect());
            a.setQuestionBank(qb);
            bankAnswerRepository.save(a);
        }

        return toDTO(qb);
    }

    public List<QuestionBankDTO> createQuestions(Long examId, List<QuestionBankDTO> dtoList) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy môn thi"));

        return dtoList.stream().map(dto -> {
            QuestionBank qb = new QuestionBank();
            qb.setContent(dto.getContent());
            qb.setMultipleChoice(dto.isMultipleChoice());
            qb.setScore(dto.getScore());
            qb.setDifficulty(dto.getDifficulty());
            qb.setExam(exam);
            qb = questionBankRepository.save(qb);

            for (BankAnswerDTO adto : dto.getAnswers()) {
                BankAnswer a = new BankAnswer();
                a.setContent(adto.getContent());
                a.setCorrect(adto.isCorrect());
                a.setQuestionBank(qb);
                bankAnswerRepository.save(a);
            }

            return toDTO(qb);
        }).collect(Collectors.toList());
    }

    private QuestionBankDTO toDTO(QuestionBank q) {
        List<BankAnswerDTO> answers = q.getAnswers().stream()
                .map(a -> new BankAnswerDTO(a.getId(), q.getId(), a.getContent(), a.isCorrect()))
                .collect(Collectors.toList());

        return new QuestionBankDTO(
                q.getId(),
                q.getExam().getId(),
                q.getContent(),
                q.isMultipleChoice(),
                q.getScore(),
                q.getDifficulty(),
                answers
        );
    }
}

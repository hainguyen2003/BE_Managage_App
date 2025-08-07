package org.exammanagement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.exammanagement.dto.BankQuestionSetDTO;
import org.exammanagement.dto.BankSetAnswerDTO;
import org.exammanagement.dto.BankSetQuestionDTO;
import org.exammanagement.model.*;
import org.exammanagement.repository.*;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BankGeneratedSetServiceImpl implements BankGeneratedSetService {

    private final ExamRepository examRepository;
    private final QuestionBankRepository questionBankRepository;
    private final BankQuestionSetRepository bankQuestionSetRepository;
    private final BankSetQuestionRepository bankSetQuestionRepository;
    private final BankSetAnswerRepository bankSetAnswerRepository;

    @Override
    public BankQuestionSetDTO createSetFromBank(Long examId, String name, List<Long> bankQuestionIds, Integer duration) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        BankQuestionSet set = new BankQuestionSet();
        set.setName(name);
        set.setExam(exam);
        set.setDuration(duration);
        set = bankQuestionSetRepository.save(set);

        for (Long qid : bankQuestionIds) {
            QuestionBank qb = questionBankRepository.findById(qid)
                    .orElseThrow(() -> new RuntimeException("QuestionBank not found"));

            BankSetQuestion snapshot = new BankSetQuestion();
            snapshot.setQuestionSet(set);
            snapshot.setContent(qb.getContent());
            snapshot.setMultipleChoice(qb.isMultipleChoice());
            snapshot.setScore(qb.getScore());
            snapshot = bankSetQuestionRepository.save(snapshot);

            for (BankAnswer ba : qb.getAnswers()) {
                BankSetAnswer ans = new BankSetAnswer();
                ans.setQuestion(snapshot);
                ans.setContent(ba.getContent());
                ans.setCorrect(ba.isCorrect());
                bankSetAnswerRepository.save(ans);
            }
        }

        final Long finalSetId = set.getId();

        return getSetsByExam(examId).stream()
                .filter(s -> s.getId().equals(finalSetId))
                .findFirst()
                .orElseThrow();
    }

    @Override
    public List<BankQuestionSetDTO> getSetsByExam(Long examId) {
        return bankQuestionSetRepository.findByExam_Id(examId).stream().map(set -> {
            List<BankSetQuestionDTO> questions = bankSetQuestionRepository.findByQuestionSet_Id(set.getId()).stream()
                    .map(q -> {
                        List<BankSetAnswerDTO> answers = bankSetAnswerRepository.findByQuestion_Id(q.getId()).stream()
                                .map(a -> new BankSetAnswerDTO(a.getId(), a.getContent(), a.isCorrect()))
                                .toList();
                        return new BankSetQuestionDTO(q.getId(), q.getContent(), q.isMultipleChoice(), q.getScore(), answers);
                    }).toList();
            return new BankQuestionSetDTO(set.getId(), set.getName(), examId, set.getEnabled(), set.getApproved(), set.getDuration(), set.getLastUsedAt(), questions);
        }).toList();
    }

    @Override
    public ByteArrayResource exportJson(Long setId) {
        BankQuestionSet set = bankQuestionSetRepository.findById(setId)
                .orElseThrow(() -> new RuntimeException("Set not found"));
        List<BankSetQuestionDTO> questions = bankSetQuestionRepository.findByQuestionSet_Id(setId).stream()
                .map(q -> {
                    List<BankSetAnswerDTO> answers = bankSetAnswerRepository.findByQuestion_Id(q.getId()).stream()
                            .map(a -> new BankSetAnswerDTO(a.getId(), a.getContent(), a.isCorrect())).toList();
                    return new BankSetQuestionDTO(q.getId(), q.getContent(), q.isMultipleChoice(), q.getScore(), answers);
                }).toList();
        try {
            Map<String, Object> result = Map.of("duration", set.getDuration(), "questions", questions);
            String json = new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(result);
            return new ByteArrayResource(json.getBytes());
        } catch (Exception e) {
            throw new RuntimeException("Export JSON error: " + e.getMessage());
        }
    }
}
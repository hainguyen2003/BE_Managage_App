package org.exammanagement.service;

import lombok.RequiredArgsConstructor;
import org.exammanagement.model.*;
import org.exammanagement.model.enums.DifficultyLevel;
import org.exammanagement.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GeneratedExamService {

    private final ExamRepository examRepository;
    private final QuestionBankRepository questionBankRepository;
    private final QuestionSetRepository questionSetRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final UsedQuestionHistoryRepository usedQuestionHistoryRepository;

    public QuestionSet generateExam(Long examId, String name, int totalQuestions, int duration,
                                    int easyPercent, int mediumPercent, int hardPercent) {

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam không tồn tại"));

        // Lấy tất cả các ID câu hỏi đã được dùng trong đề khác của kỳ thi này
        List<UsedQuestionHistory> usedHistory = usedQuestionHistoryRepository.findByQuestionBank_Exam(exam);
        Set<Long> usedQuestionIds = new HashSet<>();
        for (UsedQuestionHistory used : usedHistory) {
            usedQuestionIds.add(used.getQuestionBank().getId());
        }

        // Lọc các câu hỏi theo độ khó và chưa dùng (dùng Collectors.toList để tránh immutable list)
        List<QuestionBank> easyList = questionBankRepository.findByExamAndDifficulty(exam, DifficultyLevel.EASY)
                .stream().filter(q -> !usedQuestionIds.contains(q.getId()))
                .collect(Collectors.toList());

        List<QuestionBank> mediumList = questionBankRepository.findByExamAndDifficulty(exam, DifficultyLevel.MEDIUM)
                .stream().filter(q -> !usedQuestionIds.contains(q.getId()))
                .collect(Collectors.toList());

        List<QuestionBank> hardList = questionBankRepository.findByExamAndDifficulty(exam, DifficultyLevel.HARD)
                .stream().filter(q -> !usedQuestionIds.contains(q.getId()))
                .collect(Collectors.toList());

        // Trộn ngẫu nhiên
        Collections.shuffle(easyList);
        Collections.shuffle(mediumList);
        Collections.shuffle(hardList);

        int easyCount = totalQuestions * easyPercent / 100;
        int mediumCount = totalQuestions * mediumPercent / 100;
        int hardCount = totalQuestions - easyCount - mediumCount;

        if (easyList.size() < easyCount || mediumList.size() < mediumCount || hardList.size() < hardCount) {
            throw new RuntimeException("Không đủ số lượng câu hỏi theo độ khó yêu cầu");
        }

        List<QuestionBank> selected = new ArrayList<>();
        selected.addAll(easyList.subList(0, easyCount));
        selected.addAll(mediumList.subList(0, mediumCount));
        selected.addAll(hardList.subList(0, hardCount));

        // Tạo QuestionSet mới
        QuestionSet questionSet = new QuestionSet();
        questionSet.setName(name);
        questionSet.setExam(exam);
        questionSet.setEnabled(false);
        questionSet.setDuration(duration);
        questionSet = questionSetRepository.save(questionSet);

        // Tạo Question và Answer từ QuestionBank, đồng thời lưu lịch sử
        for (QuestionBank qb : selected) {
            Question q = new Question();
            q.setContent(qb.getContent());
            q.setExam(exam);
            q.setMultipleChoice(qb.isMultipleChoice());
            q.setScore(qb.getScore());
            q.setQuestionSet(questionSet);
            q = questionRepository.save(q);

            for (BankAnswer bankAnswer : qb.getAnswers()) {
                Answer copy = new Answer();
                copy.setContent(bankAnswer.getContent());
                copy.setCorrect(bankAnswer.isCorrect());
                copy.setQuestion(q);
                answerRepository.save(copy);
            }

            UsedQuestionHistory history = new UsedQuestionHistory();
            history.setQuestionBank(qb);
            history.setQuestionSet(questionSet);
            usedQuestionHistoryRepository.save(history);
        }

        return questionSet;
    }
}

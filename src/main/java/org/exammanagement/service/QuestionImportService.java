package org.exammanagement.service;

import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.dto.QuestionDTO;
import org.exammanagement.model.Answer;
import org.exammanagement.model.Exam;
import org.exammanagement.model.Question;
import org.exammanagement.model.QuestionSet;
import org.exammanagement.repository.AnswerRepository;
import org.exammanagement.repository.ExamRepository;
import org.exammanagement.repository.QuestionRepository;
import org.exammanagement.repository.QuestionSetRepository;
import org.exammanagement.util.ExcelParserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuestionImportService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private QuestionSetRepository questionSetRepository;

    /**
     *  Import file Excel đề thi, xử lý lưu dữ liệu vào DB (không lưu file Excel gốc)
     */
//    public int importCombinedExcel(MultipartFile file, Long examId) {
//        try (InputStream inputStream = file.getInputStream()) {
//            Exam exam = examRepository.findById(examId)
//                    .orElseThrow(() -> new RuntimeException("Exam not found: " + examId));
//
//            QuestionSet questionSet = new QuestionSet();
//            questionSet.setName(file.getOriginalFilename());
//            questionSet.setExam(exam);
//            questionSet = questionSetRepository.save(questionSet);
//
//            List<QuestionDTO> dtos = ExcelParserUtil.parseCombinedQuestionAnswerExcel(inputStream, examId);
//
//            int count = 0;
//            for (QuestionDTO dto : dtos) {
//                if (questionRepository.existsByContentAndExam_Id(dto.getContent(), examId)) {
//                    continue;
//                }
//
//                Question question = new Question();
//                question.setContent(dto.getContent().trim());
//                question.setMultipleChoice(dto.isMultipleChoice());
//                question.setExam(exam);
//                question.setQuestionSet(questionSet);
//                question.setScore(dto.getScore()); //
//                question = questionRepository.save(question);
//
//                for (AnswerDTO ans : dto.getAnswers()) {
//                    if (ans.getContent() == null || ans.getContent().trim().isEmpty()) continue;
//                    Answer answer = new Answer();
//                    answer.setContent(ans.getContent().trim());
//                    answer.setCorrect(ans.isCorrect());
//                    answer.setQuestion(question);
//                    answerRepository.save(answer);
//                }
//
//                count++;
//            }
//
//            return count;
//
//        } catch (Exception e) {
//            throw new RuntimeException("❌ Error importing Excel: " + e.getMessage());
//        }
//    }

    /**
     *  In preview nội dung câu hỏi từ file Excel ra console
     */
    public void previewQuestions(MultipartFile file, Long examId) {
        try (InputStream inputStream = file.getInputStream()) {
            List<QuestionDTO> questions = ExcelParserUtil.parseCombinedQuestionAnswerExcel(inputStream, examId);
            for (int i = 0; i < questions.size(); i++) {
                QuestionDTO q = questions.get(i);
                System.out.println("🟩 Câu hỏi " + (i + 1) + ": " + q.getContent());

                if (!q.getContent().trim().endsWith("?") && !q.getContent().trim().endsWith(":")) {
                    System.out.println("  ⚠️ Cảnh báo: Câu hỏi không có dấu kết thúc.");
                }

                for (AnswerDTO a : q.getAnswers()) {
                    System.out.println("   - " + a.getContent() + (a.isCorrect() ? " ✅" : ""));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("❌ Error previewing Excel: " + e.getMessage());
        }
    }

    /**
     *  Xoá toàn bộ câu hỏi (và đáp án) của một kỳ thi
     */
    public int deleteQuestionsByExamId(Long examId) {
        List<Question> questions = questionRepository.findByExamId(examId);
        for (Question q : questions) {
            answerRepository.deleteAll(answerRepository.findByQuestionId(q.getId()));
        }
        questionRepository.deleteAll(questions);
        return questions.size();
    }
    // rà soát lỗi
    public Map<String, Object> importCombinedExcel(MultipartFile file, Long examId) {
        Map<String, Object> result = new HashMap<>();
        String rawName = file.getOriginalFilename();
        String setName = rawName != null ? rawName.replaceFirst("[.][^.]+$", "") : "unknown";

        if (questionSetRepository.existsByExamIdAndNameIgnoreCase(examId, setName)) {
            result.put("imported", 0);
            result.put("skipped", true);
            result.put("name", setName);
            return result;
        }

        try (InputStream inputStream = file.getInputStream()) {
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new RuntimeException("Exam not found: " + examId));

            QuestionSet questionSet = new QuestionSet();
            questionSet.setName(setName);
            questionSet.setExam(exam);
            questionSet = questionSetRepository.save(questionSet);

            List<QuestionDTO> dtos = ExcelParserUtil.parseCombinedQuestionAnswerExcel(inputStream, examId);
            int count = 0;

            for (QuestionDTO dto : dtos) {
                if (questionRepository.existsByContentAndExam_Id(dto.getContent(), examId)) continue;

                Question question = new Question();
                question.setContent(dto.getContent().trim());
                question.setMultipleChoice(dto.isMultipleChoice());
                question.setExam(exam);
                question.setQuestionSet(questionSet);
                question.setScore(dto.getScore());
                question = questionRepository.save(question);

                for (AnswerDTO ans : dto.getAnswers()) {
                    if (ans.getContent() == null || ans.getContent().trim().isEmpty()) continue;
                    Answer answer = new Answer();
                    answer.setContent(ans.getContent().trim());
                    answer.setCorrect(ans.isCorrect());
                    answer.setQuestion(question);
                    answerRepository.save(answer);
                }
                count++;
            }

            result.put("imported", count);
            result.put("skipped", false);
            result.put("name", setName);
            return result;

        } catch (Exception e) {
            throw new RuntimeException("❌ Error importing Excel: " + e.getMessage());
        }
    }

}

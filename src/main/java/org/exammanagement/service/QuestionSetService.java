package org.exammanagement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.dto.QuestionDTO;
import org.exammanagement.dto.QuestionSetDTO;
import org.exammanagement.model.Answer;
import org.exammanagement.model.Question;
import org.exammanagement.model.QuestionSet;
import org.exammanagement.repository.AnswerRepository;
import org.exammanagement.repository.QuestionRepository;
import org.exammanagement.repository.QuestionSetRepository;
import org.exammanagement.util.ExcelExportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

@Service
public class QuestionSetService {

    @Autowired
    private QuestionSetRepository questionSetRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    //  Lấy danh sách bộ đề theo môn thi (examId)
    public List<QuestionSetDTO> getByExam(Long examId) {
        return questionSetRepository.findByExamId(examId).stream()
                .map(set -> {
                    QuestionSetDTO dto = new QuestionSetDTO(
                            set.getId(),
                            set.getName(),
                            set.getExam().getId(),
                            set.getQuestions().size(),
                            set.getDuration()
                    );
                    dto.setEnabled(set.isEnabled());
                    dto.setLastUsedAt(set.getLastUsedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    //  Lấy chi tiết 1 bộ đề
    public QuestionSetDTO getById(Long setId) {
        QuestionSet set = questionSetRepository.findById(setId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bộ đề với ID: " + setId));
        QuestionSetDTO dto = new QuestionSetDTO(
                set.getId(),
                set.getName(),
                set.getExam().getId(),
                set.getQuestions().size(),
                set.getDuration()
        );
        dto.setEnabled(set.isEnabled());
        dto.setLastUsedAt(set.getLastUsedAt());
        return dto;
    }

    //  Xoá bộ đề theo ID
    public void deleteById(Long setId) {
        if (!questionSetRepository.existsById(setId)) {
            throw new RuntimeException("Bộ đề không tồn tại với ID: " + setId);
        }
        questionSetRepository.deleteById(setId);
    }

    //  Export bộ đề ra file Excel
    public ByteArrayResource exportToExcel(Long setId) {
        QuestionSet set = questionSetRepository.findById(setId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bộ đề với ID: " + setId));

        List<Question> questions = questionRepository.findByQuestionSetId(setId);
        List<QuestionDTO> questionDTOs = questions.stream().map(q -> {
            List<AnswerDTO> answers = answerRepository.findByQuestionId(q.getId()).stream()
                    .map(a -> new AnswerDTO(a.getId(), q.getId(), a.getContent(), a.isCorrect()))
                    .collect(Collectors.toList());
            return new QuestionDTO(
                    q.getId(),
                    q.getExam().getId(),
                    q.getContent(),
                    q.isMultipleChoice(),
                    answers,
                    q.getScore()
            );
        }).collect(Collectors.toList());

        return ExcelExportUtil.exportQuestionSetToExcel(questionDTOs, set.getName());
    }

    //  Export bộ đề sang JSON cho frontend
    public ByteArrayResource exportToJson(Long setId) {
        QuestionSet set = questionSetRepository.findById(setId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bộ đề với ID: " + setId));

        List<Question> questions = questionRepository.findByQuestionSetId(setId);
        List<QuestionDTO> questionDTOs = questions.stream().map(q -> {
            List<AnswerDTO> answers = answerRepository.findByQuestionId(q.getId()).stream()
                    .map(a -> new AnswerDTO(a.getId(), q.getId(), a.getContent(), a.isCorrect()))
                    .collect(Collectors.toList());
            return new QuestionDTO(
                    q.getId(),
                    q.getExam().getId(),
                    q.getContent(),
                    q.isMultipleChoice(),
                    answers,
                    q.getScore()
            );
        }).collect(Collectors.toList());

        try {
            ObjectMapper mapper = new ObjectMapper();
            // ✅ Gói lại toàn bộ thông tin gồm duration + câu hỏi
            Map<String, Object> result = Map.of(
                    "duration", set.getDuration(),
                    "questions", questionDTOs
            );
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
            return new ByteArrayResource(json.getBytes());
        } catch (Exception e) {
            throw new RuntimeException("❌ Lỗi khi xuất JSON: " + e.getMessage());
        }
    }


    //  Trả danh sách câu hỏi (thô)
    public List<QuestionDTO> getQuestionDTOs(Long setId) {
        List<Question> questions = questionRepository.findByQuestionSetId(setId);
        return questions.stream().map(q -> {
            List<AnswerDTO> answers = answerRepository.findByQuestionId(q.getId()).stream()
                    .map(a -> new AnswerDTO(a.getId(), q.getId(), a.getContent(), a.isCorrect()))
                    .collect(Collectors.toList());
            return new QuestionDTO(q.getId(), q.getExam().getId(), q.getContent(), q.isMultipleChoice(), answers, q.getScore());
        }).collect(Collectors.toList());
    }

    public ByteArrayResource generateSampleTemplate() {
        return ExcelExportUtil.generateSampleTemplate();
    }

    //  Cập nhật trạng thái enable
    public void updateEnabled(Long setId, boolean enabled) {
        QuestionSet set = questionSetRepository.findById(setId).orElseThrow();
        set.setEnabled(enabled);
        questionSetRepository.save(set);
    }

    //  Đánh dấu đã sử dụng
    public void markAsUsed(Long setId) {
        QuestionSet set = questionSetRepository.findById(setId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bộ đề với ID: " + setId));

        set.setEnabled(false);
        set.setLastUsedAt(LocalDateTime.now());
        questionSetRepository.save(set);
    }

    //  Lấy các bộ đề đã bật (enabled)
    public List<QuestionSetDTO> getEnabledByExam(Long examId) {
        List<QuestionSet> sets = questionSetRepository.findByExamIdAndEnabledTrue(examId);
        return sets.stream()
                .map(set -> {
                    QuestionSetDTO dto = new QuestionSetDTO(
                            set.getId(),
                            set.getName(),
                            set.getExam().getId(),
                            set.getQuestions().size(),
                            set.getDuration()
                    );
                    dto.setEnabled(set.isEnabled());
                    dto.setLastUsedAt(set.getLastUsedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    //  Cập nhật thời gian thi (duration) cho 1 bộ đề
    public void updateDuration(Long setId, int duration) {
        QuestionSet set = questionSetRepository.findById(setId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bộ đề với ID: " + setId));
        set.setDuration(duration);
        questionSetRepository.save(set);
    }

    //  Kiểm tra tên & nội dung bộ đề có bị trùng trong kỳ thi không
    public boolean isDuplicateQuestionSet(String name, List<QuestionDTO> newQuestions, Long examId) {
        List<QuestionSet> existingSets = questionSetRepository.findByExamId(examId);
        String newHash = calculateQuestionSetHash(newQuestions);

        for (QuestionSet set : existingSets) {
            if (Objects.equals(set.getName(), name)) return true;

            List<Question> existingQuestions = questionRepository.findByQuestionSetId(set.getId());
            List<QuestionDTO> existingDTOs = existingQuestions.stream().map(q -> {
                List<AnswerDTO> answers = answerRepository.findByQuestionId(q.getId()).stream()
                        .map(a -> new AnswerDTO(a.getId(), q.getId(), a.getContent(), a.isCorrect()))
                        .collect(Collectors.toList());
                return new QuestionDTO(q.getId(), q.getExam().getId(), q.getContent(), q.isMultipleChoice(), answers, q.getScore());
            }).collect(Collectors.toList());

            String existingHash = calculateQuestionSetHash(existingDTOs);
            if (newHash.equals(existingHash)) return true;
        }
        return false;
    }

    //  Tạo hash từ nội dung đề để phát hiện trùng nội dung
    private String calculateQuestionSetHash(List<QuestionDTO> questions) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            StringBuilder content = new StringBuilder();
            for (QuestionDTO q : questions) {
                content.append(q.getContent());
                for (AnswerDTO a : q.getAnswers()) {
                    content.append(a.getContent()).append(a.isCorrect());
                }
            }
            byte[] hashBytes = md.digest(content.toString().getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Không thể tạo mã hash", e);
        }
    }

    // câập nhật chỉnh sửa
    @Transactional
    public void updateQuestionsInSet(Long setId, List<QuestionDTO> updatedQuestions) {
        // Lấy bộ đề đầy đủ để lấy cả exam
        QuestionSet set = questionSetRepository.findById(setId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bộ đề với ID: " + setId));

        // Xoá toàn bộ câu hỏi cũ
        questionRepository.deleteByQuestionSetId(setId);

        for (QuestionDTO qdto : updatedQuestions) {
            Question question = new Question();
            question.setContent(qdto.getContent());
            question.setMultipleChoice(qdto.isMultipleChoice());
            question.setScore(qdto.getScore());

            question.setQuestionSet(set);
            question.setExam(set.getExam());

            question = questionRepository.save(question);

            for (AnswerDTO adto : qdto.getAnswers()) {
                Answer answer = new Answer();
                answer.setQuestion(question);
                answer.setContent(adto.getContent());
                answer.setCorrect(adto.isCorrect());
                answerRepository.save(answer);
            }
        }
    }
    // duyệt đề
    public QuestionSet approveSet(Long setId) {
        QuestionSet set = questionSetRepository.findById(setId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đề"));

        set.setEnabled(true);
        set.setApproved(true);
        set.setLastUsedAt(LocalDateTime.now());

        return questionSetRepository.save(set);
    }


}


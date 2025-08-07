package org.exammanagement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.dto.QuestionDTO;
import org.exammanagement.model.Question;
import org.exammanagement.model.QuestionSet;
import org.exammanagement.repository.AnswerRepository;
import org.exammanagement.repository.QuestionRepository;
import org.exammanagement.repository.QuestionSetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class JsonExportService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private QuestionSetRepository questionSetRepository;

    /**
     *  tạo file JSON từ ds câu hỏi theo bộ đề + duration
     */
    public ByteArrayResource exportQuestionSetToJson(Long questionSetId) {
        try {
            // Lấy bộ đề để lấy thời gian làm bài
            QuestionSet questionSet = questionSetRepository.findById(questionSetId)
                    .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy bộ đề với ID: " + questionSetId));

            List<Question> questions = questionRepository.findByQuestionSetId(questionSetId);
            List<QuestionDTO> questionDTOs = questions.stream().map(q -> {
                List<AnswerDTO> answers = answerRepository.findByQuestionId(q.getId()).stream()
                        .map(a -> new AnswerDTO(a.getId(), q.getId(), a.getContent(), a.isCorrect()))
                        .collect(Collectors.toList());
                return new QuestionDTO(q.getId(), q.getExam().getId(), q.getContent(), q.isMultipleChoice(), answers, q.getScore());
            }).collect(Collectors.toList());

            // Gộp lại thành JSON gồm duration + questions
            Map<String, Object> exportData = new HashMap<>();
            exportData.put("duration", questionSet.getDuration());
            exportData.put("questions", questionDTOs);

            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(exportData);

            return new ByteArrayResource(json.getBytes());
        } catch (Exception e) {
            throw new RuntimeException("❌ Lỗi sinh file JSON bộ đề: " + e.getMessage());
        }
    }
}
    
package org.exammanagement.service;

import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.dto.QuestionDTO;
import org.exammanagement.model.Exam;
import org.exammanagement.model.Question;
import org.exammanagement.repository.AnswerRepository;
import org.exammanagement.repository.ExamRepository;
import org.exammanagement.repository.QuestionRepository;
import org.exammanagement.util.ExcelExportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private AnswerRepository answerRepository;


    public List<QuestionDTO> getQuestionsByExamId(Long examId) {
        List<Question> questions = questionRepository.findByExamId(examId);
        return questions.stream()
                .map(q -> new QuestionDTO(
                        q.getId(),
                        q.getExam().getId(),
                        q.getContent(),
                        q.isMultipleChoice(),
                        q.getAnswers().stream()
                                .map(a -> new AnswerDTO(a.getId(), q.getId(), a.getContent(), a.isCorrect()))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());  // convert Stream -> List
    }

    public Question addQuestion(QuestionDTO questionDTO) {
        Exam exam = examRepository.findById(questionDTO.getExamId())
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + questionDTO.getExamId()));

        Question question = new Question();
        question.setExam(exam);
        question.setContent(questionDTO.getContent());
        question.setMultipleChoice(questionDTO.isMultipleChoice());

        return questionRepository.save(question);
    }

    public void deleteQuestion(Long questionId) {
        questionRepository.deleteById(questionId);
    }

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
}

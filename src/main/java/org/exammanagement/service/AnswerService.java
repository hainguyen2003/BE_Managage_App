package org.exammanagement.service;

import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.model.Answer;
import org.exammanagement.model.Question;
import org.exammanagement.repository.AnswerRepository;
import org.exammanagement.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnswerService {

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private QuestionRepository questionRepository;

    public List<AnswerDTO> getAnswersByQuestionId(Long questionId) {
        List<Answer> answers = answerRepository.findByQuestionId(questionId);
        return answers.stream()
                .map(a -> new AnswerDTO(a.getId(), a.getQuestion().getId(), a.getContent(), a.isCorrect()))
                .collect(Collectors.toList());
    }

    public Answer addAnswer(AnswerDTO answerDTO) {
        Question question = questionRepository.findById(answerDTO.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found with ID: " + answerDTO.getQuestionId()));

        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setContent(answerDTO.getContent());
        answer.setCorrect(answerDTO.isCorrect());

        return answerRepository.save(answer);
    }

    public void deleteAnswer(Long answerId) {
        answerRepository.deleteById(answerId);
    }
}

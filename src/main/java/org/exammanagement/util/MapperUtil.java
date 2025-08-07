package org.exammanagement.util;

import org.exammanagement.dto.*;
import org.exammanagement.model.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MapperUtil {

    //  Exam -> ExamDTO
    public static ExamDTO toExamDTO(Exam exam) {
        return new ExamDTO(
                exam.getId(),
                exam.getName(),
                exam.getDescription(),
                exam.getStartTime(),
                exam.getEndTime(),
                Optional.ofNullable(exam.getQuestions()).map(List::size).orElse(0)
        );
    }

    // ExamDTO -> Exam
    public static Exam toExam(ExamDTO dto) {
        Exam exam = new Exam();
        exam.setId(dto.getId());
        exam.setName(dto.getName());
        exam.setDescription(dto.getDescription());
        exam.setStartTime(dto.getStartTime());
        exam.setEndTime(dto.getEndTime());
        return exam;
    }

    //  Question -> QuestionDTO
    public static QuestionDTO toQuestionDTO(Question question) {
        return new QuestionDTO(
                question.getId(),
                Optional.ofNullable(question.getExam()).map(Exam::getId).orElse(null),
                question.getContent(),
                question.isMultipleChoice(),
                Optional.ofNullable(question.getAnswers())
                        .map(answers -> answers.stream()
                                .map(MapperUtil::toAnswerDTO)
                                .collect(Collectors.toList()))
                        .orElse(Collections.emptyList())
        );
    }

    //  QuestionDTO -> Question
    public static Question toQuestion(QuestionDTO dto, Exam exam) {
        Question question = new Question();
        question.setId(dto.getId());
        question.setExam(exam);
        question.setContent(dto.getContent());
        question.setMultipleChoice(dto.isMultipleChoice());
        return question;
    }

    //  Answer  -> AnswerDTO
    public static AnswerDTO toAnswerDTO(Answer answer) {
        return new AnswerDTO(
                answer.getId(),
                Optional.ofNullable(answer.getQuestion()).map(Question::getId).orElse(null),
                answer.getContent(),
                answer.isCorrect()
        );
    }

    //  AnswerDTO -> Answer
    public static Answer toAnswer(AnswerDTO dto, Question question) {
        Answer answer = new Answer();
        answer.setId(dto.getId());
        answer.setQuestion(question);
        answer.setContent(dto.getContent());
        answer.setCorrect(dto.isCorrect());
        return answer;
    }

    //  ExamResult -> ExamResultDTO
    public static ExamResultDTO toExamResultDTO(ExamResult result) {
        return new ExamResultDTO(
                result.getStudentId(),
                Optional.ofNullable(result.getExam()).map(Exam::getId).orElse(null),
                result.getScore()
        );
    }
}

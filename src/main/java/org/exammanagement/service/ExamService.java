package org.exammanagement.service;

import org.exammanagement.dto.ExamDTO;
import org.exammanagement.model.Exam;
import org.exammanagement.repository.ExamRepository;
import org.exammanagement.util.MapperUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExamService {

    @Autowired
    private ExamRepository examRepository;

    // ds kthi
    public List<ExamDTO> getAllExams() {
        List<Exam> exams = examRepository.findAll();
        return exams.stream()
                .map(exam -> new ExamDTO(
                        exam.getId(),
                        exam.getName(),
                        exam.getDescription(),
                        exam.getStartTime(),
                        exam.getEndTime(),
                        exam.getQuestions().size()))
                .collect(Collectors.toList());
    }

    // tt ctiet kthi
    public ExamDTO getExamById(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));

        return new ExamDTO(
                exam.getId(),
                exam.getName(),
                exam.getDescription(),
                exam.getStartTime(),
                exam.getEndTime(),
                exam.getQuestions().size()
        );
    }

    // creat kthi
    public ExamDTO createExam(ExamDTO examDTO) {
        Exam exam = new Exam();
        exam.setName(examDTO.getName());
        exam.setDescription(examDTO.getDescription());
        exam.setStartTime(examDTO.getStartTime());
        exam.setEndTime(examDTO.getEndTime());

        Exam savedExam = examRepository.save(exam);
        return new ExamDTO(savedExam.getId(), savedExam.getName(), savedExam.getDescription(), savedExam.getStartTime(), savedExam.getEndTime(), savedExam.getQuestions().size());
    }

    //edit
    public ExamDTO updateExam(Long id, ExamDTO dto) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy kỳ thi với ID: " + id));

        exam.setName(dto.getName());
        exam.setDescription(dto.getDescription());
        exam.setStartTime(dto.getStartTime());
        exam.setEndTime(dto.getEndTime());

        Exam saved = examRepository.save(exam);
        return MapperUtil.toExamDTO(saved);
    }


    // delete  ID
    public void deleteExam(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));

        examRepository.delete(exam);
    }
    //tgian hiệu lực
    public List<ExamDTO> getActiveExams() {
        LocalDateTime now = LocalDateTime.now();
        return examRepository.findAll().stream()
                .filter(e -> e.getStartTime() != null && e.getEndTime() != null)
                .filter(e -> now.isAfter(e.getStartTime()) && now.isBefore(e.getEndTime()))
                .map(MapperUtil::toExamDTO)
                .collect(Collectors.toList());
    }

}

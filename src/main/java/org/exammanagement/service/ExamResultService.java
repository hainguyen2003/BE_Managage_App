package org.exammanagement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.exammanagement.dto.ExamResultDTO;
import org.exammanagement.dto.ResultSessionDTO;
import org.exammanagement.dto.StudentScoreDTO;
import org.exammanagement.model.Exam;
import org.exammanagement.model.ExamResult;
import org.exammanagement.repository.ExamRepository;
import org.exammanagement.repository.ExamResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ExamResultService {

    @Autowired
    private ExamResultRepository examResultRepository;

    @Autowired
    private ExamRepository examRepository;

    //  Imp kq file .json upl
    public void importResultsFromFile(String fileName) {
        try {
            // read file  uploads/result-json/
            ObjectMapper mapper = new ObjectMapper();
            ResultSessionDTO session = mapper.readValue(
                    Paths.get("uploads/result-json/" + fileName).toFile(),
                    ResultSessionDTO.class
            );

            // Tìm Exam theo subject
            Exam exam = examRepository.findAll().stream()
                    .filter(e -> e.getDescription().equalsIgnoreCase(session.getSubject()) ||
                            e.getName().equalsIgnoreCase(session.getSubject()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy kỳ thi phù hợp với môn: " + session.getSubject()));

            // save kq từng sv
            for (StudentScoreDTO s : session.getStudents()) {
                ExamResult result = new ExamResult();
                result.setStudentId(parseStudentId(s.getStudentId())); //  SV001 → 1
                result.setExam(exam);
                result.setScore((int) Math.round(s.getScore())); // ltròn--> int
                examResultRepository.save(result);
            }

        } catch (Exception e) {
            throw new RuntimeException("❌ Lỗi khi đọc file kết quả: " + e.getMessage());
        }
    }

    private Long parseStudentId(String idStr) {
        // Loại bỏ ( SV001 → 1)
        try {
            return Long.parseLong(idStr.replaceAll("\\D+", ""));
        } catch (Exception e) {
            throw new RuntimeException("Mã sinh viên không hợp lệ: " + idStr);
        }
    }

    //  kq examId
    public List<ExamResultDTO> getExamResults(Long examId) {
        return examResultRepository.findByExamId(examId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // kq studentId
    public List<ExamResultDTO> getResultsByStudentId(Long studentId) {
        return examResultRepository.findAll().stream()
                .filter(r -> r.getStudentId() != null && r.getStudentId().equals(studentId))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Kq  1 sv on 1 kthi
    public ExamResultDTO getResultByStudentAndExam(Long studentId, Long examId) {
        Optional<ExamResult> result = examResultRepository.findAll().stream()
                .filter(r -> r.getStudentId() != null && r.getExam() != null &&
                        r.getStudentId().equals(studentId) && r.getExam().getId().equals(examId))
                .findFirst();

        return result.map(this::toDTO).orElse(null);
    }

    // Convert entity → DTO
    private ExamResultDTO toDTO(ExamResult r) {
        return new ExamResultDTO(
                r.getStudentId(),
                r.getExam() != null ? r.getExam().getId() : null,
                r.getScore()
        );
    }
}

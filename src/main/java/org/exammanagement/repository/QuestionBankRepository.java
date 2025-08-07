package org.exammanagement.repository;

import org.exammanagement.model.QuestionBank;
import org.exammanagement.model.enums.DifficultyLevel;
import org.exammanagement.model.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionBankRepository extends JpaRepository<QuestionBank, Long> {
    List<QuestionBank> findByExamAndDifficulty(Exam exam, DifficultyLevel difficulty);
    List<QuestionBank> findByExam_Id(Long examId);
}

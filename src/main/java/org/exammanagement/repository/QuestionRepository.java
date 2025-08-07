package org.exammanagement.repository;

import org.exammanagement.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByExamId(Long examId);
    List<Question> findByQuestionSetId(Long questionSetId);
    boolean existsByContentAndExam_Id(String content, Long examId);

    void deleteByQuestionSetId(Long setId);

}

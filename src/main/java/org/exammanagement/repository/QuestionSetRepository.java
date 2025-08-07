package org.exammanagement.repository;

import org.exammanagement.model.QuestionSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionSetRepository extends JpaRepository<QuestionSet, Long> {
    List<QuestionSet> findByExamId(Long examId);
    List<QuestionSet> findByExamIdAndEnabledTrue(Long examId);

    boolean existsByExamIdAndNameIgnoreCase(Long examId, String setName);
}

package org.exammanagement.repository;

import org.exammanagement.model.BankQuestionSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BankQuestionSetRepository extends JpaRepository<BankQuestionSet, Long> {
    List<BankQuestionSet> findByExam_Id(Long examId);
}

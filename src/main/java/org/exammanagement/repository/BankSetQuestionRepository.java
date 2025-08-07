package org.exammanagement.repository;

import org.exammanagement.model.BankSetQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BankSetQuestionRepository extends JpaRepository<BankSetQuestion, Long> {
    List<BankSetQuestion> findByQuestionSet_Id(Long setId);
}

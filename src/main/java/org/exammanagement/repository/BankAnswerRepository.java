package org.exammanagement.repository;

import org.exammanagement.model.BankAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BankAnswerRepository extends JpaRepository<BankAnswer, Long> {
    List<BankAnswer> findByQuestionBank_Id(Long questionBankId);
}

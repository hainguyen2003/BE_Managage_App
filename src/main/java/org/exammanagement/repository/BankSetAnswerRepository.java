package org.exammanagement.repository;

import org.exammanagement.model.BankSetAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BankSetAnswerRepository extends JpaRepository<BankSetAnswer, Long> {
    List<BankSetAnswer> findByQuestion_Id(Long questionId);
}


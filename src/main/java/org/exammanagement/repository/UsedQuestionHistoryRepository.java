package org.exammanagement.repository;

import org.exammanagement.model.Exam;
import org.exammanagement.model.QuestionBank;
import org.exammanagement.model.UsedQuestionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsedQuestionHistoryRepository extends JpaRepository<UsedQuestionHistory, Long> {

    // Lấy lịch sử sử dụng các câu hỏi cụ thể
    List<UsedQuestionHistory> findByQuestionBankIn(List<QuestionBank> questionBankList);

    // Lấy lịch sử sử dụng các câu hỏi theo kỳ thi (Exam)
    List<UsedQuestionHistory> findByQuestionBank_Exam(Exam exam);
}

package org.exammanagement.repository;

import org.exammanagement.model.ExamFile;
import org.exammanagement.model.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamFileRepository extends JpaRepository<ExamFile, Long> {
    //  tìm file
    List<ExamFile> findByExam(Exam exam);
}

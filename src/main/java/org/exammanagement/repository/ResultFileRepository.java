package org.exammanagement.repository;

import org.exammanagement.model.ResultFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResultFileRepository extends JpaRepository<ResultFile, Long> {

    // Lấy các file theo mã môn thi
    List<ResultFile> findByExam_Id(Long examId);

    // Lấy tất cả file theo tên file chứa một phần keyword
    List<ResultFile> findByFileNameContainingIgnoreCase(String keyword);
}

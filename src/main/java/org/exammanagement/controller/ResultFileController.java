package org.exammanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.exammanagement.dto.ResultSessionDTO;
import org.exammanagement.dto.StudentScoreDTO;
import org.exammanagement.model.ResultFile;
import org.exammanagement.model.StudentAnswerPayload;
import org.exammanagement.service.ResultFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/result-files")
public class ResultFileController {

    @Autowired
    private ResultFileService resultFileService;

    // Upload 1 file summary (.json)
    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            String msg = resultFileService.importSessionResultFile(file);
            return ResponseEntity.ok(msg);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Lỗi khi xử lý file: " + e.getMessage());
        }
    }

    //  Upload bằng payload json (summary + bài làm + báo cáo)
    @PostMapping("/upload-student-answers")
    public ResponseEntity<String> uploadAll(@RequestBody StudentAnswerPayload payload) {
        try {
            resultFileService.saveFullSessionPackage(payload);
            return ResponseEntity.ok("✅ Đã lưu kết quả và bài làm cho ca thi: " + payload.getSummary().getSessionCode());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Upload thất bại: " + e.getMessage());
        }
    }

    //  Upload toàn bộ thư mục bằng multipart
    @PostMapping("/upload-folder")
    public ResponseEntity<String> uploadFolder(@RequestParam("files") List<MultipartFile> files,
                                               @RequestParam("sessionCode") String sessionCode) {
        try {
            resultFileService.saveUploadedFiles(files, sessionCode);
            return ResponseEntity.ok("✅ Đã lưu tất cả file trong thư mục: " + sessionCode);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Upload folder lỗi: " + e.getMessage());
        }
    }

    // Danh sách file đã upload
    @GetMapping("/list")
    public ResponseEntity<List<String>> listUploadedFiles() {
        return ResponseEntity.ok(resultFileService.listUploadedFiles());
    }

    // Xem nội dung file summary
    @GetMapping("/view")
    public ResponseEntity<Object> viewAnyJsonFile(@RequestParam("fileName") String fileName) {
        try {
            Path filePath = Paths.get("uploads", "result-json", fileName);
            ObjectMapper mapper = new ObjectMapper();
            Object json = mapper.readValue(filePath.toFile(), Object.class); // đọc mọi định dạng JSON
            return ResponseEntity.ok(json);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Không đọc được file JSON: " + e.getMessage());
        }
    }


    // Thống kê file .json
    @GetMapping("/statistics")
    public ResponseEntity<String> getStatistics(@RequestParam("fileName") String fileName) {
        try {
            ResultSessionDTO session = resultFileService.readResultFile(fileName);
            List<StudentScoreDTO> students = session.getStudents();

            if (students == null || students.isEmpty()) {
                return ResponseEntity.ok("📂 File không có dữ liệu sinh viên.");
            }

            int total = students.size();
            double average = students.stream().mapToDouble(StudentScoreDTO::getScore).average().orElse(0);
            double max = students.stream().mapToDouble(StudentScoreDTO::getScore).max().orElse(0);
            double min = students.stream().mapToDouble(StudentScoreDTO::getScore).min().orElse(0);

            StudentScoreDTO topStudent = students.stream()
                    .max(Comparator.comparingDouble(StudentScoreDTO::getScore))
                    .orElse(null);

            StringBuilder result = new StringBuilder();
            result.append(" Thống kê kết quả - ").append(session.getSubject()).append("\n")
                    .append(" Tổng số sinh viên: ").append(total).append("\n")
                    .append(" Điểm trung bình: ").append(String.format("%.2f", average)).append("\n")
                    .append(" Điểm cao nhất: ").append(max).append("\n")
                    .append(" Điểm thấp nhất: ").append(min).append("\n");

            if (topStudent != null) {
                result.append(" Kết quả cao nhất: ").append(topStudent.getName())
                        .append(" (").append(topStudent.getStudentId())
                        .append(") với ").append(topStudent.getScore()).append(" điểm\n");
            }

            return ResponseEntity.ok(result.toString());

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Lỗi khi thống kê: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<ResultFile>> getAllUploadedResults() {
        return ResponseEntity.ok(resultFileService.getAllUploadedFiles());
    }

}

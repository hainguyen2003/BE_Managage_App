package org.exammanagement.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.dto.QuestionDTO;
import org.springframework.core.io.ByteArrayResource;

import java.io.ByteArrayOutputStream;
import java.util.List;

public class ExcelExportUtil {

    public static ByteArrayResource exportQuestionSetToExcel(List<QuestionDTO> questions, String sheetName) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName != null ? sheetName : "BoDe");

            // Header
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("STT");
            header.createCell(1).setCellValue("Loại câu hỏi");
            header.createCell(2).setCellValue("Câu hỏi");
            header.createCell(3).setCellValue("Đáp án A");
            header.createCell(4).setCellValue("Đáp án B");
            header.createCell(5).setCellValue("Đáp án C");
            header.createCell(6).setCellValue("Đáp án D");
            header.createCell(7).setCellValue("Đáp án đúng");
            header.createCell(8).setCellValue("Điểm"); // 🆕

            int rowIdx = 1;
            for (int i = 0; i < questions.size(); i++) {
                QuestionDTO q = questions.get(i);
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(q.isMultipleChoice() ? "chọn nhiều" : "chọn 1");
                row.createCell(2).setCellValue(q.getContent());

                List<AnswerDTO> answers = q.getAnswers();
                StringBuilder correctLabel = new StringBuilder();
                String[] labels = {"A", "B", "C", "D"};

                for (int j = 0; j < 4; j++) {
                    if (j < answers.size()) {
                        row.createCell(3 + j).setCellValue(answers.get(j).getContent());
                        if (answers.get(j).isCorrect()) {
                            if (correctLabel.length() > 0) correctLabel.append(";");
                            correctLabel.append(labels[j]);
                        }
                    }
                }

                row.createCell(7).setCellValue(correctLabel.toString());
                row.createCell(8).setCellValue(q.getScore()); // 🆕
            }

            // Ghi vào stream
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                return new ByteArrayResource(out.toByteArray());
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi export file Excel: " + e.getMessage());
        }
    }
    public static ByteArrayResource generateSampleTemplate() {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("MauDe");

            // Header
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("STT");
            header.createCell(1).setCellValue("Loại câu hỏi");
            header.createCell(2).setCellValue("Câu hỏi");
            header.createCell(3).setCellValue("Đáp án A");
            header.createCell(4).setCellValue("Đáp án B");
            header.createCell(5).setCellValue("Đáp án C");
            header.createCell(6).setCellValue("Đáp án D");
            header.createCell(7).setCellValue("Đáp án đúng");
            header.createCell(8).setCellValue("Điểm");

            // Mẫu dữ liệu dòng 1
            Row sample = sheet.createRow(1);
            sample.createCell(0).setCellValue(1);
            sample.createCell(1).setCellValue("chọn 1"); // hoặc "chọn nhiều"
            sample.createCell(2).setCellValue("Đâu là thủ đô của Việt Nam?");
            sample.createCell(3).setCellValue("TP. HCM");
            sample.createCell(4).setCellValue("Đà Nẵng");
            sample.createCell(5).setCellValue("Huế");
            sample.createCell(6).setCellValue("Hà Nội");
            sample.createCell(7).setCellValue("D");
            sample.createCell(8).setCellValue(1.0);

            // Xuất file ra mảng byte
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return new ByteArrayResource(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("❌ Lỗi tạo file mẫu Excel: " + e.getMessage());
        }
    }

}

package org.exammanagement.util;

import org.exammanagement.dto.AnswerDTO;
import org.exammanagement.dto.QuestionDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ExcelParserUtil {

    public static List<QuestionDTO> parseCombinedQuestionAnswerExcel(InputStream inputStream, Long examId) {
        List<QuestionDTO> questions = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String type = getCellString(row.getCell(1)).toLowerCase();
                String questionContent = getCellString(row.getCell(2));
                String correctAnswers = getCellString(row.getCell(7)).toUpperCase();

                // ✅ Đọc cột "Điểm" (J - index 8)
                double score = 1.0;
                try {
                    String scoreStr = getCellString(row.getCell(8)).trim();
                    if (!scoreStr.isEmpty()) {
                        score = Double.parseDouble(scoreStr);
                    }
                } catch (Exception e) {
                    // giữ mặc định score = 1.0
                }

                QuestionDTO question = new QuestionDTO();
                question.setContent(questionContent);
                question.setExamId(examId);
                question.setMultipleChoice(type.contains("nhiều"));
                question.setScore(score); // ✅ GÁN ĐÚNG

                List<AnswerDTO> answers = new ArrayList<>();
                String[] labels = {"A", "B", "C", "D"};

                for (int j = 0; j < 4; j++) {
                    String content = getCellString(row.getCell(3 + j)).trim();
                    if (!content.isEmpty()) {
                        answers.add(new AnswerDTO(content, correctAnswers.contains(labels[j])));
                    }
                }

                question.setAnswers(answers);
                questions.add(question);
            }

        } catch (Exception e) {
            throw new RuntimeException("❌ Lỗi đọc file Excel: " + e.getMessage());
        }

        return questions;
    }

    private static String getCellString(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue();
        if (cell.getCellType() == CellType.NUMERIC) {
            double value = cell.getNumericCellValue();
            if (value == (long) value) {
                return String.valueOf((long) value); // ví dụ 1.0 → "1"
            } else {
                return String.valueOf(value); // ví dụ 0.25 → "0.25"
            }
        }
        if (cell.getCellType() == CellType.BOOLEAN) return String.valueOf(cell.getBooleanCellValue());
        return "";
    }
}
    
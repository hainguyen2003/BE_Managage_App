package org.exammanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BankQuestionSetDTO {
    private Long id;
    private String name;
    private Long examId;
    private boolean enabled;
    private boolean approved;
    private Integer duration;
    private LocalDateTime lastUsedAt;
    private List<BankSetQuestionDTO> questions;
}
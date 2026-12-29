package com.jxust.grade.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成绩批量保存请求参数
 */
@Data
public class ScoreSaveDTO {

    @NotNull(message = "教学任务不能为空")
    private Long taskId;

    private List<Item> items;

    @Data
    public static class Item {
        @NotNull(message = "学生不能为空")
        private Long studentId;
        private BigDecimal usualScore;
        private BigDecimal examScore;
    }
}

package com.jxust.grade.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 成绩计算规则（全校统一）：总评成绩 = 平时成绩 * 30% + 期末成绩 * 70%
 * 绩点采用五分制分段换算，不及格绩点为 0
 */
public final class ScoreRule {

    /** 平时成绩权重 */
    public static final BigDecimal USUAL_WEIGHT = new BigDecimal("0.3");
    /** 期末成绩权重 */
    public static final BigDecimal EXAM_WEIGHT = new BigDecimal("0.7");

    private ScoreRule() {
    }

    public static BigDecimal total(BigDecimal usual, BigDecimal exam) {
        if (usual == null || exam == null) {
            return null;
        }
        return usual.multiply(USUAL_WEIGHT)
                .add(exam.multiply(EXAM_WEIGHT))
                .setScale(1, RoundingMode.HALF_UP);
    }

    public static BigDecimal gradePoint(BigDecimal total) {
        if (total == null) {
            return null;
        }
        double s = total.doubleValue();
        double gp;
        if (s >= 90) {
            gp = 4.0;
        } else if (s >= 85) {
            gp = 3.7;
        } else if (s >= 82) {
            gp = 3.3;
        } else if (s >= 78) {
            gp = 3.0;
        } else if (s >= 75) {
            gp = 2.7;
        } else if (s >= 72) {
            gp = 2.3;
        } else if (s >= 68) {
            gp = 2.0;
        } else if (s >= 64) {
            gp = 1.5;
        } else if (s >= 60) {
            gp = 1.0;
        } else {
            gp = 0.0;
        }
        return BigDecimal.valueOf(gp).setScale(1, RoundingMode.HALF_UP);
    }
}

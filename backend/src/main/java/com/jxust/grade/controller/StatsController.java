package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.service.StatsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计分析接口
 */
@RestController
@RequestMapping("/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    /** 单个教学任务成绩分布 */
    @GetMapping("/task/{taskId}")
    public Result<Map<String, Object>> taskStat(@PathVariable Long taskId) {
        return Result.ok(statsService.taskStat(taskId));
    }

    /** 班级排名 */
    @GetMapping("/class-rank")
    public Result<List<Map<String, Object>>> classRank(Long clazzId, Long semesterId) {
        return Result.ok(statsService.classRank(clazzId, semesterId));
    }

    @GetMapping("/major")
    public Result<List<Map<String, Object>>> majorStat() {
        return Result.ok(statsService.majorStat());
    }

    @GetMapping("/semester")
    public Result<List<Map<String, Object>>> semesterStat() {
        return Result.ok(statsService.semesterStat());
    }

    @GetMapping("/course")
    public Result<List<Map<String, Object>>> courseStat(Long semesterId) {
        return Result.ok(statsService.courseStat(semesterId));
    }

    @GetMapping("/gpa-rank")
    public Result<List<Map<String, Object>>> gpaRank(Long semesterId, Integer limit) {
        return Result.ok(statsService.gpaRank(semesterId, limit == null ? 20 : limit));
    }
}

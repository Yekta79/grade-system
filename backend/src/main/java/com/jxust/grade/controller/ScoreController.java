package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.dto.ScoreSaveDTO;
import com.jxust.grade.entity.Score;
import com.jxust.grade.security.AuthContext;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.ScoreService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 成绩管理接口：录入、提交、解锁、学生查询
 */
@RestController
@RequestMapping("/scores")
public class ScoreController {

    private final ScoreService service;

    public ScoreController(ScoreService service) {
        this.service = service;
    }

    /** 按教学任务查询成绩清单（教师录入页面） */
    @GetMapping("/task/{taskId}")
    @RequireRole({"TEACHER", "ADMIN"})
    public Result<List<Score>> byTask(@PathVariable Long taskId) {
        return Result.ok(service.listByTask(taskId, AuthContext.current()));
    }

    /** 批量暂存成绩 */
    @PostMapping("/save")
    @RequireRole({"TEACHER", "ADMIN"})
    public Result<Void> save(@RequestBody @Valid ScoreSaveDTO dto) {
        service.saveBatch(dto, AuthContext.current());
        return Result.ok("成绩已暂存", null);
    }

    /** 提交成绩，提交后锁定 */
    @PostMapping("/submit/{taskId}")
    @RequireRole({"TEACHER", "ADMIN"})
    public Result<Void> submit(@PathVariable Long taskId) {
        service.submit(taskId, AuthContext.current());
        return Result.ok("成绩提交成功", null);
    }

    /** 管理员解锁成绩，允许教师重新修改 */
    @PostMapping("/unlock/{taskId}")
    @RequireRole("ADMIN")
    public Result<Void> unlock(@PathVariable Long taskId) {
        service.unlock(taskId);
        return Result.ok("已解锁，教师可重新修改", null);
    }

    /** 学生查询本人成绩 */
    @GetMapping("/my")
    @RequireRole("STUDENT")
    public Result<List<Score>> myScores(Long semesterId) {
        return Result.ok(service.listByStudent(AuthContext.current().getRefId(), semesterId));
    }

    /** 学生成绩汇总（绩点、学分、挂科数） */
    @GetMapping("/my/summary")
    @RequireRole("STUDENT")
    public Result<Map<String, Object>> mySummary() {
        return Result.ok(service.studentSummary(AuthContext.current().getRefId()));
    }

    /** 学生各学期绩点趋势 */
    @GetMapping("/my/trend")
    @RequireRole("STUDENT")
    public Result<List<Map<String, Object>>> myTrend() {
        return Result.ok(service.semesterTrend(AuthContext.current().getRefId()));
    }
}

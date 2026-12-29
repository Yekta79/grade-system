package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.TeachingTask;
import com.jxust.grade.security.AuthContext;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教学任务（排课）接口
 */
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    /** 教学任务列表：教师只能看到自己的任务 */
    @GetMapping
    public Result<PageResult<TeachingTask>> page(PageQuery query, Long semesterId, Long clazzId, Long teacherId) {
        Long tid = "TEACHER".equals(AuthContext.currentRole()) ? AuthContext.current().getRefId() : teacherId;
        return Result.ok(service.page(query, semesterId, tid, clazzId));
    }

    @GetMapping("/my")
    @RequireRole("TEACHER")
    public Result<List<TeachingTask>> myTasks() {
        return Result.ok(service.listByTeacher(AuthContext.current().getRefId()));
    }

    @GetMapping("/{id}")
    public Result<TeachingTask> detail(@PathVariable Long id) {
        return Result.ok(service.findById(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody @Valid TeachingTask task) {
        service.save(task);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("删除成功", null);
    }
}

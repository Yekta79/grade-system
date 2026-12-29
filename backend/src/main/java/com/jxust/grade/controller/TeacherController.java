package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.TeacherService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教师管理接口
 */
@RestController
@RequestMapping("/teachers")
@RequireRole("ADMIN")
public class TeacherController {

    private final TeacherService service;

    public TeacherController(TeacherService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<Teacher>> page(PageQuery query, Long deptId) {
        return Result.ok(service.page(query, deptId));
    }

    @GetMapping("/all")
    public Result<List<Teacher>> all() {
        return Result.ok(service.listAll());
    }

    @PostMapping
    public Result<Void> save(@RequestBody @Valid Teacher teacher) {
        service.save(teacher);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("删除成功", null);
    }
}

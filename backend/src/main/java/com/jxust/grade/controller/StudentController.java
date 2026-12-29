package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Student;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生管理接口
 */
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<PageResult<Student>> page(PageQuery query, Long clazzId) {
        return Result.ok(service.page(query, clazzId));
    }

    @GetMapping("/{id}")
    public Result<Student> detail(@PathVariable Long id) {
        return Result.ok(service.findById(id));
    }

    @GetMapping("/clazz/{clazzId}")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<List<Student>> byClazz(@PathVariable Long clazzId) {
        return Result.ok(service.listByClazz(clazzId));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody @Valid Student student) {
        service.save(student);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("删除成功", null);
    }
}

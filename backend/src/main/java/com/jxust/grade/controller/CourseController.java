package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Course;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程管理接口
 */
@RestController
@RequestMapping("/courses")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<Course>> page(PageQuery query, String courseType) {
        return Result.ok(service.page(query, courseType));
    }

    @GetMapping("/all")
    public Result<List<Course>> all() {
        return Result.ok(service.listAll());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody @Valid Course course) {
        service.save(course);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("删除成功", null);
    }
}

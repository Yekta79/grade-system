package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.SemesterService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学期管理接口
 */
@RestController
@RequestMapping("/semesters")
public class SemesterController {

    private final SemesterService service;

    public SemesterController(SemesterService service) {
        this.service = service;
    }

    @GetMapping("/all")
    public Result<List<Semester>> all() {
        return Result.ok(service.listAll());
    }

    @GetMapping("/current")
    public Result<Semester> current() {
        return Result.ok(service.current());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody Semester semester) {
        service.save(semester);
        return Result.ok("保存成功", null);
    }

    @PutMapping("/{id}/current")
    @RequireRole("ADMIN")
    public Result<Void> setCurrent(@PathVariable Long id) {
        service.setCurrent(id);
        return Result.ok("已设为当前学期", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("删除成功", null);
    }
}

package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Major;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.MajorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 专业管理接口
 */
@RestController
@RequestMapping("/majors")
public class MajorController {

    private final MajorService service;

    public MajorController(MajorService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<Major>> page(PageQuery query, Long deptId) {
        return Result.ok(service.page(query, deptId));
    }

    @GetMapping("/all")
    public Result<List<Major>> all() {
        return Result.ok(service.listAll());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody Major major) {
        service.save(major);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("删除成功", null);
    }
}

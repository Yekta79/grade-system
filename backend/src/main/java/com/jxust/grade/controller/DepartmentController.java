package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Department;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.DepartmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 院系管理接口（仅管理员）
 */
@RestController
@RequestMapping("/departments")
@RequireRole("ADMIN")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<Department>> page(PageQuery query) {
        return Result.ok(service.page(query));
    }

    @GetMapping("/all")
    public Result<List<Department>> all() {
        return Result.ok(service.listAll());
    }

    @PostMapping
    public Result<Void> save(@RequestBody Department dept) {
        service.save(dept);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("删除成功", null);
    }
}

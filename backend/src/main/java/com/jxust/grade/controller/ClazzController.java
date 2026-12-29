package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.ClazzService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 班级管理接口
 */
@RestController
@RequestMapping("/classes")
public class ClazzController {

    private final ClazzService service;

    public ClazzController(ClazzService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<Clazz>> page(PageQuery query, Long majorId) {
        return Result.ok(service.page(query, majorId));
    }

    @GetMapping("/all")
    public Result<List<Clazz>> all() {
        return Result.ok(service.listAll());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody Clazz clazz) {
        service.save(clazz);
        return Result.ok("保存成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("删除成功", null);
    }
}

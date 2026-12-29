package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.security.AuthContext;
import com.jxust.grade.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 首页仪表盘接口，按当前登录角色返回不同统计口径
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final StatsService statsService;

    public DashboardController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(statsService.dashboard(AuthContext.current()));
    }
}

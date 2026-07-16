package com.yunlan.analysis.controller;

import com.yunlan.analysis.service.BigscreenService;
import com.yunlan.common.result.Result;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 大屏展示：单接口返回整屏模块数据（60 秒快照）
 */
@RestController
@RequestMapping("/api/analysis/bigscreen")
public class BigscreenController {

    private final BigscreenService bigscreenService;

    public BigscreenController(BigscreenService bigscreenService) {
        this.bigscreenService = bigscreenService;
    }

    @PreAuthorize("@permission.hasPermission('analysis:bigscreen:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        return Result.ok(bigscreenService.summary());
    }
}

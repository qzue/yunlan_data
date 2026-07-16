package com.yunlan.data.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.common.util.MaskUtil;
import com.yunlan.data.entity.DataJobLog;
import com.yunlan.data.mapper.DataJobLogMapper;
import com.yunlan.data.service.SummaryJobService;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 汇总任务：执行记录查询 + 手动重跑
 */
@RestController
@RequestMapping("/api/data/jobs")
public class JobController {

    private final DataJobLogMapper jobLogMapper;
    private final SummaryJobService summaryJobService;

    public JobController(DataJobLogMapper jobLogMapper, SummaryJobService summaryJobService) {
        this.jobLogMapper = jobLogMapper;
        this.summaryJobService = summaryJobService;
    }

    @PreAuthorize("@permission.hasPermission('data:job:view')")
    @GetMapping("/logs")
    public Result<List<DataJobLog>> logs() {
        List<DataJobLog> logs = jobLogMapper.selectList(new LambdaQueryWrapper<DataJobLog>()
                .orderByDesc(DataJobLog::getId)
                .last("LIMIT 100"));
        logs.forEach(log -> log.setErrorMessage(MaskUtil.maskSensitive(log.getErrorMessage())));
        return Result.ok(logs);
    }

    @Data
    public static class RerunRequest {
        private LocalDate dateStart;
        private LocalDate dateEnd;
    }

    @PreAuthorize("@permission.hasPermission('data:job:execute')")
    @OperationLog(module = "数据中心", type = "EXECUTE", name = "手动重跑汇总任务")
    @PostMapping("/rerun")
    public Result<DataJobLog> rerun(@RequestBody RerunRequest request) {
        return Result.ok(summaryJobService.rebuild(
                request.getDateStart(), request.getDateEnd(), 2,
                SecurityUtil.getLoginUser().getUserId()));
    }
}

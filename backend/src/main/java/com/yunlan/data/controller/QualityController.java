package com.yunlan.data.controller;

import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.data.mapper.QualityMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 数据质量监控：手动检查 / 汇总 / 问题列表 / 处置
 */
@RestController
@RequestMapping("/api/data/quality")
public class QualityController {

    private final QualityMapper qualityMapper;

    public QualityController(QualityMapper qualityMapper) {
        this.qualityMapper = qualityMapper;
    }

    @PreAuthorize("@permission.hasPermission('data:quality:view')")
    @GetMapping("/summary")
    public Result<List<Map<String, Object>>> summary() {
        return Result.ok(qualityMapper.selectSummary());
    }

    @PreAuthorize("@permission.hasPermission('data:quality:view')")
    @GetMapping("/issues")
    public Result<List<Map<String, Object>>> issues(
            @RequestParam(required = false) String issueType,
            @RequestParam(required = false) Integer fixStatus) {
        return Result.ok(qualityMapper.selectIssues(issueType, fixStatus, 200));
    }

    @PreAuthorize("@permission.hasPermission('data:quality:check')")
    @OperationLog(module = "数据中心", type = "EXECUTE", name = "手动数据质量检查")
    @PostMapping("/check")
    public Result<Map<String, Integer>> check() {
        int orders = qualityMapper.scanOrderIssues();
        int leads = qualityMapper.scanLeadIssues();
        int duplicates = qualityMapper.scanDuplicateLeadPhones();
        return Result.ok(Map.of("orderIssues", orders, "leadIssues", leads, "duplicatePhones", duplicates));
    }

    @PreAuthorize("@permission.hasPermission('data:quality:check')")
    @OperationLog(module = "数据中心", type = "UPDATE", name = "标记质量问题已修复")
    @PostMapping("/issues/{id}/fixed")
    public Result<Void> markFixed(@PathVariable Long id) {
        qualityMapper.updateFixStatus(id, 1, SecurityUtil.getLoginUser().getUserId());
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('data:quality:check')")
    @OperationLog(module = "数据中心", type = "UPDATE", name = "忽略质量问题")
    @PostMapping("/issues/{id}/ignore")
    public Result<Void> ignore(@PathVariable Long id) {
        qualityMapper.updateFixStatus(id, 2, SecurityUtil.getLoginUser().getUserId());
        return Result.ok();
    }
}

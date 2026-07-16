package com.yunlan.analysis.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.entity.AnalysisReportConfig;
import com.yunlan.analysis.entity.AnalysisReportTask;
import com.yunlan.analysis.mapper.ReportConfigMapper;
import com.yunlan.analysis.mapper.ReportTaskMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.excel.ExcelExportUtil;
import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.common.util.MaskUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 报表中心：内置日报/月报按配置生成 Excel（同步流式下载 + 生成记录）
 */
@RestController
@RequestMapping("/api/reports")
public class ReportsController {

    private final ReportConfigMapper configMapper;
    private final ReportTaskMapper taskMapper;
    private final AnalysisEngine engine;
    private final AnalysisSupport support;

    public ReportsController(ReportConfigMapper configMapper, ReportTaskMapper taskMapper,
                             AnalysisEngine engine, AnalysisSupport support) {
        this.configMapper = configMapper;
        this.taskMapper = taskMapper;
        this.engine = engine;
        this.support = support;
    }

    @PreAuthorize("@permission.hasPermission('analysis:reports:view')")
    @GetMapping("/configs")
    public Result<List<AnalysisReportConfig>> configs() {
        return Result.ok(configMapper.selectList(new LambdaQueryWrapper<AnalysisReportConfig>()
                .eq(AnalysisReportConfig::getStatus, 1)
                .orderByAsc(AnalysisReportConfig::getId)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:reports:view')")
    @GetMapping("/tasks")
    public Result<List<AnalysisReportTask>> tasks() {
        List<AnalysisReportTask> tasks = taskMapper.selectList(new LambdaQueryWrapper<AnalysisReportTask>()
                .orderByDesc(AnalysisReportTask::getId)
                .last("LIMIT 100"));
        tasks.forEach(task -> task.setErrorMessage(MaskUtil.maskSensitive(task.getErrorMessage())));
        return Result.ok(tasks);
    }

    /** 报表预览数据：按日期逐行返回经营核心指标 */
    @PreAuthorize("@permission.hasPermission('analysis:reports:view')")
    @GetMapping("/preview")
    public Result<List<Map<String, Object>>> preview(AnalysisQuery q) {
        return Result.ok(reportRows(q));
    }

    /** 生成并下载报表（同时写生成记录） */
    @PreAuthorize("@permission.hasPermission('analysis:reports:export')")
    @OperationLog(module = "报表中心", type = "EXPORT", name = "报表生成下载")
    @GetMapping("/generate")
    public void generate(@RequestParam String reportCode, AnalysisQuery q,
                         HttpServletResponse response) throws IOException {
        AnalysisReportConfig config = configMapper.selectOne(
                new LambdaQueryWrapper<AnalysisReportConfig>()
                        .eq(AnalysisReportConfig::getReportCode, reportCode));
        if (config == null) {
            throw new BusinessException("报表配置不存在: " + reportCode);
        }
        q.normalize();
        AnalysisReportTask task = new AnalysisReportTask();
        task.setTaskNo("RPT" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        task.setReportId(config.getId());
        task.setReportName(config.getReportName());
        task.setBizDateStart(q.getStartDate());
        task.setBizDateEnd(q.getEndDate());
        task.setFileType("XLSX");
        task.setStatus(1);
        task.setStartTime(LocalDateTime.now());
        task.setCreatedBy(SecurityUtil.getLoginUser().getUserId());
        taskMapper.insert(task);
        try {
            List<Map<String, Object>> rows = reportRows(q);
            List<List<Object>> data = new ArrayList<>();
            for (Map<String, Object> row : rows) {
                data.add(List.of(row.get("date"), row.get("salesAmount"), row.get("actualAmount"),
                        row.get("refundAmount"), row.get("orderCount"), row.get("paidOrderCount"),
                        row.get("leadCount"), row.get("newCustomerCount"), row.get("dealCustomerCount")));
            }
            ExcelExportUtil.writeDynamic(response, config.getReportName(),
                    List.of("日期", "销售额", "实收金额", "退款金额", "订单数", "成交订单数",
                            "新增线索", "新增客户", "成交客户"), data);
            task.setStatus(2);
            task.setFileName(config.getReportName() + ".xlsx");
        } catch (Exception e) {
            task.setStatus(3);
            task.setErrorMessage(MaskUtil.maskSensitive(e.getMessage()));
            throw e;
        } finally {
            task.setFinishTime(LocalDateTime.now());
            taskMapper.updateById(task);
        }
    }

    private List<Map<String, Object>> reportRows(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        String dateExpr = AnalysisEngine.granularityExpr(q.getTimeGranularity());
        List<Map<String, Object>> sales = engine.rows(StatTable.SALES_DAILY,
                dateExpr + " AS `date`, IFNULL(SUM(sales_amount),0) AS salesAmount, "
                        + "IFNULL(SUM(actual_amount),0) AS actualAmount, IFNULL(SUM(refund_amount),0) AS refundAmount, "
                        + "IFNULL(SUM(order_count),0) AS orderCount, IFNULL(SUM(paid_order_count),0) AS paidOrderCount",
                "`date`", "`date`", null, null, q, p);
        List<Map<String, Object>> leads = engine.rows(StatTable.LEAD_DAILY,
                dateExpr + " AS `date`, IFNULL(SUM(lead_count),0) AS leadCount",
                "`date`", "`date`", null, null, q, p);
        List<Map<String, Object>> customers = engine.rows(StatTable.CUSTOMER_DAILY,
                dateExpr + " AS `date`, IFNULL(SUM(new_customer_count),0) AS newCustomerCount, "
                        + "IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount",
                "`date`", "`date`", null, null, q, p);
        Map<String, Map<String, Object>> merged = new java.util.LinkedHashMap<>();
        for (Map<String, Object> row : sales) {
            merged.put(String.valueOf(row.get("date")), new java.util.HashMap<>(row));
        }
        for (Map<String, Object> row : leads) {
            merged.computeIfAbsent(String.valueOf(row.get("date")), k -> {
                Map<String, Object> m = new java.util.HashMap<>();
                m.put("date", k);
                return m;
            }).putAll(row);
        }
        for (Map<String, Object> row : customers) {
            merged.computeIfAbsent(String.valueOf(row.get("date")), k -> {
                Map<String, Object> m = new java.util.HashMap<>();
                m.put("date", k);
                return m;
            }).putAll(row);
        }
        List<Map<String, Object>> result = new ArrayList<>(merged.values());
        for (Map<String, Object> row : result) {
            row.putIfAbsent("salesAmount", 0);
            row.putIfAbsent("actualAmount", 0);
            row.putIfAbsent("refundAmount", 0);
            row.putIfAbsent("orderCount", 0);
            row.putIfAbsent("paidOrderCount", 0);
            row.putIfAbsent("leadCount", 0);
            row.putIfAbsent("newCustomerCount", 0);
            row.putIfAbsent("dealCustomerCount", 0);
        }
        result.sort(java.util.Comparator.comparing(r -> String.valueOf(r.get("date"))));
        return result;
    }
}

package com.yunlan.analysis.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunlan.analysis.entity.DimMetric;
import com.yunlan.analysis.entity.MetricDashboardConfig;
import com.yunlan.analysis.mapper.DimMetricMapper;
import com.yunlan.analysis.mapper.MetricDashboardConfigMapper;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 指标中心：指标字典维护 / 分类 / 看板指标配置
 */
@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private final DimMetricMapper metricMapper;
    private final MetricDashboardConfigMapper dashboardConfigMapper;

    public MetricsController(DimMetricMapper metricMapper,
                             MetricDashboardConfigMapper dashboardConfigMapper) {
        this.metricMapper = metricMapper;
        this.dashboardConfigMapper = dashboardConfigMapper;
    }

    @PreAuthorize("@permission.hasPermission('analysis:metrics:view')")
    @GetMapping
    public Result<List<DimMetric>> list(@RequestParam(required = false) String category,
                                        @RequestParam(required = false) String keyword) {
        return Result.ok(metricMapper.selectList(new LambdaQueryWrapper<DimMetric>()
                .eq(category != null && !category.isEmpty(), DimMetric::getMetricCategory, category)
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(DimMetric::getMetricName, keyword)
                        .or().like(DimMetric::getMetricCode, keyword))
                .orderByAsc(DimMetric::getSortOrder)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:metrics:view')")
    @GetMapping("/categories")
    public Result<List<String>> categories() {
        return Result.ok(metricMapper.selectList(new LambdaQueryWrapper<DimMetric>()
                        .select(DimMetric::getMetricCategory)
                        .groupBy(DimMetric::getMetricCategory))
                .stream().map(DimMetric::getMetricCategory).toList());
    }

    @PreAuthorize("@permission.hasPermission('analysis:metrics:edit')")
    @OperationLog(module = "指标中心", type = "CREATE", name = "新增指标")
    @PostMapping
    public Result<Void> create(@RequestBody DimMetric metric) {
        metricMapper.insert(metric);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('analysis:metrics:edit')")
    @OperationLog(module = "指标中心", type = "UPDATE", name = "修改指标")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody DimMetric metric) {
        metric.setId(id);
        metricMapper.updateById(metric);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('analysis:metrics:edit')")
    @OperationLog(module = "指标中心", type = "DELETE", name = "删除指标")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        metricMapper.deleteById(id);
        return Result.ok();
    }

    /** 看板指标配置（前端指标卡片动态渲染数据源） */
    @PreAuthorize("@permission.hasPermission('analysis:metrics:view')")
    @GetMapping("/dashboard-config")
    public Result<List<MetricDashboardConfig>> dashboardConfig(@RequestParam String dashboardCode) {
        return Result.ok(dashboardConfigMapper.selectList(new LambdaQueryWrapper<MetricDashboardConfig>()
                .eq(MetricDashboardConfig::getDashboardCode, dashboardCode)
                .eq(MetricDashboardConfig::getStatus, 1)
                .orderByAsc(MetricDashboardConfig::getSortOrder)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:metrics:edit')")
    @OperationLog(module = "指标中心", type = "UPDATE", name = "修改看板指标配置")
    @PutMapping("/dashboard-config/{id}")
    public Result<Void> updateDashboardConfig(@PathVariable Long id,
                                              @RequestBody MetricDashboardConfig config) {
        config.setId(id);
        dashboardConfigMapper.updateById(config);
        return Result.ok();
    }
}

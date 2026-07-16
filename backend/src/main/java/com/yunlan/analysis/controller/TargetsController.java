package com.yunlan.analysis.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.entity.AnalysisChannelBudget;
import com.yunlan.analysis.entity.AnalysisSalesTarget;
import com.yunlan.analysis.mapper.ChannelBudgetMapper;
import com.yunlan.analysis.mapper.SalesTargetMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.datapermission.DataPermissionService;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import com.yunlan.common.util.MathUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.dec;

/**
 * 目标与预算（analysis_sales_target / analysis_channel_budget）
 */
@RestController
@RequestMapping("/api/analysis/targets")
public class TargetsController {

    private final SalesTargetMapper targetMapper;
    private final ChannelBudgetMapper budgetMapper;
    private final AnalysisEngine engine;
    private final DataPermissionService dataPermissionService;
    private final com.yunlan.system.mapper.SysPermissionMapper deptTreeMapper;

    public TargetsController(SalesTargetMapper targetMapper, ChannelBudgetMapper budgetMapper,
                             AnalysisEngine engine, DataPermissionService dataPermissionService,
                             com.yunlan.system.mapper.SysPermissionMapper deptTreeMapper) {
        this.targetMapper = targetMapper;
        this.budgetMapper = budgetMapper;
        this.engine = engine;
        this.dataPermissionService = dataPermissionService;
        this.deptTreeMapper = deptTreeMapper;
    }

    // ===== 销售目标 =====

    @PreAuthorize("@permission.hasPermission('analysis:targets:view')")
    @GetMapping("/sales/list")
    public Result<List<AnalysisSalesTarget>> salesTargets(@RequestParam int year,
                                                          @RequestParam(required = false) Integer month) {
        LambdaQueryWrapper<AnalysisSalesTarget> wrapper = new LambdaQueryWrapper<AnalysisSalesTarget>()
                .eq(AnalysisSalesTarget::getTargetYear, year)
                .eq(month != null, AnalysisSalesTarget::getTargetMonth, month)
                .orderByAsc(AnalysisSalesTarget::getTargetMonth)
                .orderByAsc(AnalysisSalesTarget::getDeptId);
        DataPermissionCondition p = dataPermissionService.build(null, null);
        return Result.ok(targetMapper.selectList(wrapper).stream().filter(t -> canAccessTarget(t, p)).toList());
    }

    @PreAuthorize("@permission.hasPermission('analysis:targets:edit')")
    @OperationLog(module = "目标预算", type = "CREATE", name = "新增销售目标")
    @PostMapping("/sales")
    public Result<Void> createTarget(@RequestBody AnalysisSalesTarget target) {
        requireTargetAccess(target);
        targetMapper.insert(target);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('analysis:targets:edit')")
    @OperationLog(module = "目标预算", type = "UPDATE", name = "修改销售目标")
    @PutMapping("/sales/{id}")
    public Result<Void> updateTarget(@PathVariable Long id, @RequestBody AnalysisSalesTarget target) {
        AnalysisSalesTarget existing = requireExistingTarget(id);
        requireTargetAccess(existing);
        requireTargetAccess(target);
        target.setId(id);
        targetMapper.updateById(target);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('analysis:targets:edit')")
    @OperationLog(module = "目标预算", type = "DELETE", name = "删除销售目标")
    @DeleteMapping("/sales/{id}")
    public Result<Void> deleteTarget(@PathVariable Long id) {
        requireTargetAccess(requireExistingTarget(id));
        targetMapper.deleteById(id);
        return Result.ok();
    }

    /** 目标完成度：目标 vs 实际（dws_team_daily 按月聚合） */
    @PreAuthorize("@permission.hasPermission('analysis:targets:completion')")
    @GetMapping("/completion")
    public Result<List<Map<String, Object>>> completion(@RequestParam int year, @RequestParam int month) {
        DataPermissionCondition p = dataPermissionService.build(null, null);
        List<AnalysisSalesTarget> targets = targetMapper.selectList(
                new LambdaQueryWrapper<AnalysisSalesTarget>()
                        .eq(AnalysisSalesTarget::getTargetYear, year)
                        .eq(AnalysisSalesTarget::getTargetMonth, month)
                        .eq(AnalysisSalesTarget::getStatus, 1)).stream()
                .filter(t -> canAccessTarget(t, p)).toList();
        YearMonth ym = YearMonth.of(year, month);
        AnalysisQuery q = new AnalysisQuery();
        q.setStartDate(ym.atDay(1));
        q.setEndDate(ym.atEndOfMonth());
        q.normalize();
        List<Map<String, Object>> actualRows = engine.rows(StatTable.TEAM_DAILY,
                "dept_id AS deptId, sales_user_id AS salesUserId, IFNULL(SUM(sales_amount),0) AS actualAmount, "
                        + "IFNULL(SUM(paid_order_count),0) AS actualOrderCount, "
                        + "IFNULL(SUM(deal_customer_count),0) AS actualCustomerCount",
                "dept_id, sales_user_id", null, null, null, q, p);
        Map<String, Map<String, Object>> actualMap = new HashMap<>();
        BigDecimal companyActual = BigDecimal.ZERO;
        for (Map<String, Object> row : actualRows) {
            actualMap.put(row.get("deptId") + ":" + row.get("salesUserId"), row);
            companyActual = companyActual.add(dec(row.get("actualAmount")));
        }
        // 部门级实际 = 该部门全部销售合计
        Map<Long, BigDecimal> deptActual = new HashMap<>();
        for (Map<String, Object> row : actualRows) {
            long deptId = AnalysisEngine.lng(row.get("deptId"));
            deptActual.merge(deptId, dec(row.get("actualAmount")), BigDecimal::add);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (AnalysisSalesTarget t : targets) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", t.getId());
            row.put("deptId", t.getDeptId());
            row.put("deptName", t.getDeptName());
            row.put("salesUserId", t.getSalesUserId());
            row.put("salesUserName", t.getSalesUserName());
            row.put("targetAmount", t.getTargetAmount());
            BigDecimal actual;
            if (t.getSalesUserId() != null && t.getSalesUserId() > 0) {
                Map<String, Object> a = actualMap.get(t.getDeptId() + ":" + t.getSalesUserId());
                actual = a == null ? BigDecimal.ZERO : dec(a.get("actualAmount"));
            } else if (t.getDeptId() != null && t.getDeptId() > 0) {
                // 部门目标：聚合本部门及全部下级部门的实际业绩
                actual = BigDecimal.ZERO;
                for (Long deptId : deptTreeMapper.selectDeptAndChildrenIds(t.getDeptId())) {
                    actual = actual.add(deptActual.getOrDefault(deptId, BigDecimal.ZERO));
                }
            } else {
                actual = companyActual;
            }
            row.put("actualAmount", actual);
            row.put("completionRate", MathUtil.rate(actual, t.getTargetAmount()));
            row.put("gapAmount", t.getTargetAmount().subtract(actual));
            result.add(row);
        }
        return Result.ok(result);
    }

    // ===== 渠道预算 =====

    @PreAuthorize("@permission.hasPermission('analysis:targets:view')")
    @GetMapping("/budgets/list")
    public Result<List<AnalysisChannelBudget>> budgets(@RequestParam int year,
                                                       @RequestParam(required = false) Integer month) {
        requireAllData("渠道预算属于公司级配置，仅全部数据权限可查看");
        return Result.ok(budgetMapper.selectList(new LambdaQueryWrapper<AnalysisChannelBudget>()
                .eq(AnalysisChannelBudget::getBudgetYear, year)
                .eq(month != null, AnalysisChannelBudget::getBudgetMonth, month)
                .orderByAsc(AnalysisChannelBudget::getBudgetMonth)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:targets:edit')")
    @OperationLog(module = "目标预算", type = "CREATE", name = "新增渠道预算")
    @PostMapping("/budgets")
    public Result<Void> createBudget(@RequestBody AnalysisChannelBudget budget) {
        requireAllData("仅全部数据权限可维护渠道预算");
        budgetMapper.insert(budget);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('analysis:targets:edit')")
    @OperationLog(module = "目标预算", type = "UPDATE", name = "修改渠道预算")
    @PutMapping("/budgets/{id}")
    public Result<Void> updateBudget(@PathVariable Long id, @RequestBody AnalysisChannelBudget budget) {
        requireAllData("仅全部数据权限可维护渠道预算");
        budget.setId(id);
        budgetMapper.updateById(budget);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('analysis:targets:edit')")
    @OperationLog(module = "目标预算", type = "DELETE", name = "删除渠道预算")
    @DeleteMapping("/budgets/{id}")
    public Result<Void> deleteBudget(@PathVariable Long id) {
        requireAllData("仅全部数据权限可维护渠道预算");
        budgetMapper.deleteById(id);
        return Result.ok();
    }

    /** 预算消耗：预算 vs 实际成本（dws_channel_daily） */
    @PreAuthorize("@permission.hasPermission('analysis:targets:view')")
    @GetMapping("/budgets/usage")
    public Result<List<Map<String, Object>>> budgetUsage(@RequestParam int year, @RequestParam int month) {
        requireAllData("渠道预算属于公司级配置，仅全部数据权限可查看");
        List<AnalysisChannelBudget> budgets = budgetMapper.selectList(
                new LambdaQueryWrapper<AnalysisChannelBudget>()
                        .eq(AnalysisChannelBudget::getBudgetYear, year)
                        .eq(AnalysisChannelBudget::getBudgetMonth, month)
                        .eq(AnalysisChannelBudget::getStatus, 1));
        YearMonth ym = YearMonth.of(year, month);
        AnalysisQuery q = new AnalysisQuery();
        q.setStartDate(ym.atDay(1));
        q.setEndDate(ym.atEndOfMonth());
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(null, null);
        List<Map<String, Object>> costRows = engine.rows(StatTable.CHANNEL_DAILY,
                "channel_id AS channelId, IFNULL(SUM(cost_amount),0) AS costAmount, "
                        + "IFNULL(SUM(actual_amount),0) AS actualAmount",
                "channel_id", null, null, "channel_id > 0", q, p);
        Map<Long, Map<String, Object>> costMap = new HashMap<>();
        for (Map<String, Object> row : costRows) {
            costMap.put(AnalysisEngine.lng(row.get("channelId")), row);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (AnalysisChannelBudget b : budgets) {
            Map<String, Object> row = new HashMap<>();
            Map<String, Object> cost = costMap.get(b.getChannelId());
            BigDecimal used = cost == null ? BigDecimal.ZERO : dec(cost.get("costAmount"));
            row.put("id", b.getId());
            row.put("channelId", b.getChannelId());
            row.put("channelName", b.getChannelName());
            row.put("budgetAmount", b.getBudgetAmount());
            row.put("usedAmount", used);
            row.put("usedRate", MathUtil.rate(used, b.getBudgetAmount()));
            row.put("remainAmount", b.getBudgetAmount().subtract(used));
            row.put("actualAmount", cost == null ? BigDecimal.ZERO : dec(cost.get("actualAmount")));
            result.add(row);
        }
        return Result.ok(result);
    }

    private AnalysisSalesTarget requireExistingTarget(Long id) {
        AnalysisSalesTarget target = targetMapper.selectById(id);
        if (target == null) {
            throw new com.yunlan.common.exception.BusinessException("销售目标不存在");
        }
        return target;
    }

    private void requireTargetAccess(AnalysisSalesTarget target) {
        if (!canAccessTarget(target, dataPermissionService.build(null, null))) {
            throw new AccessDeniedException("不能访问权限范围外的销售目标");
        }
    }

    private boolean canAccessTarget(AnalysisSalesTarget target, DataPermissionCondition p) {
        if (Boolean.TRUE.equals(p.getAllData())) {
            return true;
        }
        long deptId = target.getDeptId() == null ? 0L : target.getDeptId();
        long salesUserId = target.getSalesUserId() == null ? 0L : target.getSalesUserId();
        if (deptId == 0L) {
            return false;
        }
        if (p.getDeptIds() != null && !p.getDeptIds().contains(deptId)) {
            return false;
        }
        if (p.getSalesUserIds() != null) {
            return salesUserId > 0 && p.getSalesUserIds().contains(salesUserId);
        }
        return p.getDeptIds() != null && p.getDeptIds().contains(deptId);
    }

    private void requireAllData(String message) {
        if (!Boolean.TRUE.equals(dataPermissionService.build(null, null).getAllData())) {
            throw new AccessDeniedException(message);
        }
    }
}

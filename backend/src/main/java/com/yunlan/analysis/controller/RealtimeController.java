package com.yunlan.analysis.controller;

import com.yunlan.analysis.mapper.RealtimeMapper;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.datapermission.DataPermissionService;
import com.yunlan.common.result.Result;
import com.yunlan.common.util.MathUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.dec;

/**
 * 今日实时看板（直查 DWD 当日数据；实时性优先，不走缓存层）
 */
@RestController
@RequestMapping("/api/analysis/realtime")
public class RealtimeController {

    private final RealtimeMapper realtimeMapper;
    private final DataPermissionService dataPermissionService;

    public RealtimeController(RealtimeMapper realtimeMapper,
                              DataPermissionService dataPermissionService) {
        this.realtimeMapper = realtimeMapper;
        this.dataPermissionService = dataPermissionService;
    }

    @PreAuthorize("@permission.hasPermission('analysis:realtime:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        DataPermissionCondition p = dataPermissionService.build(null, null);
        Map<String, Object> result = new HashMap<>(realtimeMapper.selectTodaySummary(p));
        result.putAll(realtimeMapper.selectTodayLeadCustomer(p));
        // 渠道成本为公司级指标，仅全部数据权限展示
        if (Boolean.TRUE.equals(p.getAllData())) {
            BigDecimal cost = dec(realtimeMapper.selectTodayCost().get("costAmount"));
            result.put("channelCostAmount", cost);
            result.put("roi", MathUtil.rate(dec(result.get("actualAmount")), cost));
        }
        return Result.ok(result);
    }

    /** metric: sales / orders / leads */
    @PreAuthorize("@permission.hasPermission('analysis:realtime:view')")
    @GetMapping("/hourly-{metric}")
    public Result<List<TrendPointVO>> hourly(@PathVariable String metric) {
        DataPermissionCondition p = dataPermissionService.build(null, null);
        return switch (metric) {
            case "sales" -> Result.ok(realtimeMapper.selectHourlySales(p));
            case "orders" -> Result.ok(realtimeMapper.selectHourlyOrders(p));
            case "leads" -> Result.ok(realtimeMapper.selectHourlyLeads(p));
            default -> Result.fail("不支持的小时级指标");
        };
    }

    @PreAuthorize("@permission.hasPermission('analysis:realtime:view')")
    @GetMapping("/user-ranking")
    public Result<List<RankItemVO>> userRanking() {
        return Result.ok(realtimeMapper.selectTodayUserRanking(
                dataPermissionService.build(null, null), 10));
    }

    @PreAuthorize("@permission.hasPermission('analysis:realtime:view')")
    @GetMapping("/channel-ranking")
    public Result<List<RankItemVO>> channelRanking() {
        return Result.ok(realtimeMapper.selectTodayChannelRanking(
                dataPermissionService.build(null, null), 10));
    }

    @PreAuthorize("@permission.hasPermission('analysis:realtime:view')")
    @GetMapping("/product-ranking")
    public Result<List<RankItemVO>> productRanking() {
        return Result.ok(realtimeMapper.selectTodayProductRanking(
                dataPermissionService.build(null, null), 10));
    }
}

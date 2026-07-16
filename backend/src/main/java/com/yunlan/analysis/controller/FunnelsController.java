package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.DimNameService;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.FunnelStageVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.result.Result;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.lng;

/**
 * 转化漏斗（dws_funnel_daily）
 */
@RestController
@RequestMapping("/api/analysis/funnels")
public class FunnelsController {

    private static final String FUNNEL_EXPR =
            "IFNULL(SUM(impression_count),0) AS impressionCount, IFNULL(SUM(click_count),0) AS clickCount, "
            + "IFNULL(SUM(form_count),0) AS formCount, IFNULL(SUM(lead_count),0) AS leadCount, "
            + "IFNULL(SUM(valid_lead_count),0) AS validLeadCount, IFNULL(SUM(customer_count),0) AS customerCount, "
            + "IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, IFNULL(SUM(order_count),0) AS orderCount, "
            + "IFNULL(SUM(paid_order_count),0) AS paidOrderCount";

    private static final Map<String, String> DIM_COLUMNS = Map.of(
            "channel", "channel_id", "product", "product_id", "user", "sales_user_id", "dept", "dept_id");
    private static final Map<String, String> DIM_RESOLVERS = Map.of(
            "channel", "channel", "product", "product", "user", "user", "dept", "dept");

    private final AnalysisEngine engine;
    private final AnalysisSupport support;
    private final DimNameService names;

    public FunnelsController(AnalysisEngine engine, AnalysisSupport support, DimNameService names) {
        this.engine = engine;
        this.support = support;
        this.names = names;
    }

    @PreAuthorize("@permission.hasPermission('analysis:funnels:view')")
    @GetMapping("/overall")
    public Result<List<FunnelStageVO>> overall(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.FUNNEL_DAILY, FUNNEL_EXPR, q, p);
        return Result.ok(buildStages(m, true));
    }

    /** dim: channel / product / user / dept，每个维度值返回一条漏斗 */
    @PreAuthorize("@permission.hasPermission('analysis:funnels:view')")
    @GetMapping("/{dim}")
    public Result<List<Map<String, Object>>> byDim(@PathVariable String dim, AnalysisQuery q) {
        String column = DIM_COLUMNS.get(dim);
        if (column == null) {
            return Result.fail("不支持的漏斗维度");
        }
        DataPermissionCondition p = support.prepare(q);
        List<Map<String, Object>> rows = engine.rows(StatTable.FUNNEL_DAILY,
                column + " AS dimId, " + FUNNEL_EXPR, column,
                "leadCount DESC", 10, column + " > 0", q, p);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new HashMap<>();
            long dimId = lng(row.get("dimId"));
            item.put("dimId", dimId);
            item.put("name", resolveName(dim, dimId));
            // 曝光/点击/表单只在渠道粒度有数据，其他维度从线索层开始
            item.put("stages", buildStages(row, "channel".equals(dim)));
            result.add(item);
        }
        return Result.ok(result);
    }

    @PreAuthorize("@permission.hasPermission('analysis:funnels:view')")
    @GetMapping("/compare")
    public Result<List<Map<String, Object>>> compare(AnalysisQuery q) {
        return byDim("channel", q);
    }

    private String resolveName(String dim, long id) {
        return switch (DIM_RESOLVERS.get(dim)) {
            case "channel" -> names.channel(id);
            case "product" -> names.product(id);
            case "user" -> names.salesUser(id);
            case "dept" -> names.dept(id);
            default -> String.valueOf(id);
        };
    }

    /** 由漏斗汇总行构建阶段列表；withTraffic=false 时从线索层开始 */
    public static List<FunnelStageVO> buildStages(Map<String, Object> m, boolean withTraffic) {
        List<FunnelStageVO> stages = new ArrayList<>();
        long base;
        if (withTraffic && lng(m.get("impressionCount")) > 0) {
            base = lng(m.get("impressionCount"));
            stages.add(stage("曝光量", lng(m.get("impressionCount")), base));
            stages.add(stage("点击量", lng(m.get("clickCount")), base));
            stages.add(stage("表单数", lng(m.get("formCount")), base));
        } else {
            base = lng(m.get("leadCount"));
        }
        stages.add(stage("线索数", lng(m.get("leadCount")), base));
        stages.add(stage("有效线索", lng(m.get("validLeadCount")), base));
        stages.add(stage("客户数", lng(m.get("customerCount")), base));
        stages.add(stage("成交客户", lng(m.get("dealCustomerCount")), base));
        stages.add(stage("订单数", lng(m.get("orderCount")), base));
        stages.add(stage("支付订单", lng(m.get("paidOrderCount")), base));
        return stages;
    }

    private static FunnelStageVO stage(String name, long value, long base) {
        BigDecimal rate = base == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(value * 100.0 / base).setScale(2, RoundingMode.HALF_UP);
        return new FunnelStageVO(name, value, rate);
    }
}

package com.yunlan.analysis.engine;

import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用统计引擎：summary / trend / ranking / distribution 四类查询的统一入口。
 * 各模块 Service 只传固定表达式常量与业务查询参数。
 */
@Service
public class AnalysisEngine {

    private final GenericAnalysisMapper mapper;

    public AnalysisEngine(GenericAnalysisMapper mapper) {
        this.mapper = mapper;
    }

    /** 汇总：selectExpr 形如 "IFNULL(SUM(x),0) AS a, ..."，返回单行 Map */
    public Map<String, Object> summary(StatTable table, String selectExpr,
                                       AnalysisQuery q, DataPermissionCondition p) {
        List<Map<String, Object>> rows = mapper.aggregate(table.getTableName(), selectExpr,
                null, null, null, null, table.getDims(), q, p);
        return rows.isEmpty() || rows.get(0) == null ? new HashMap<>() : rows.get(0);
    }

    /** 趋势：按 q.timeGranularity 分组 */
    public List<TrendPointVO> trend(StatTable table, String valueExpr,
                                    AnalysisQuery q, DataPermissionCondition p) {
        String dateExpr = granularityExpr(q.getTimeGranularity());
        String select = dateExpr + " AS stat_key, " + valueExpr + " AS stat_value";
        List<Map<String, Object>> rows = mapper.aggregate(table.getTableName(), select,
                "stat_key", "stat_key", null, null, table.getDims(), q, p);
        List<TrendPointVO> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            TrendPointVO vo = new TrendPointVO();
            vo.setDate(String.valueOf(row.get("stat_key")));
            vo.setValue(dec(row.get("stat_value")));
            result.add(vo);
        }
        return result;
    }

    /**
     * 排行/分布：按维度分组聚合。
     * @param nameExpr   展示名表达式，如 "channel_name"
     * @param groupExpr  分组表达式，如 "channel_id, channel_name"
     * @param valueExpr  主值聚合表达式
     * @param countExpr  次数聚合表达式，可为 null
     * @param extraWhere 追加条件常量，如 "channel_id > 0"，可为 null
     */
    public List<RankItemVO> groupAgg(StatTable table, String nameExpr, String groupExpr,
                                     String valueExpr, String countExpr, String extraWhere,
                                     int limit, AnalysisQuery q, DataPermissionCondition p) {
        String select = nameExpr + " AS stat_name, " + valueExpr + " AS stat_value"
                + (countExpr != null ? ", " + countExpr + " AS stat_count" : "");
        List<Map<String, Object>> rows = mapper.aggregate(table.getTableName(), select,
                groupExpr, "stat_value DESC", limit, extraWhere, table.getDims(), q, p);
        List<RankItemVO> result = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> row : rows) {
            total = total.add(dec(row.get("stat_value")));
        }
        for (Map<String, Object> row : rows) {
            RankItemVO vo = new RankItemVO();
            vo.setName(String.valueOf(row.get("stat_name")));
            vo.setValue(dec(row.get("stat_value")));
            if (countExpr != null) {
                vo.setCount(lng(row.get("stat_count")));
            }
            if (total.compareTo(BigDecimal.ZERO) > 0) {
                vo.setRate(vo.getValue().multiply(BigDecimal.valueOf(100))
                        .divide(total, 2, java.math.RoundingMode.HALF_UP));
            } else {
                vo.setRate(BigDecimal.ZERO);
            }
            result.add(vo);
        }
        return result;
    }

    /** 多列分组查询（返回原始行，用于对比/矩阵/明细型聚合表格） */
    public List<Map<String, Object>> rows(StatTable table, String selectExpr, String groupExpr,
                                          String orderExpr, Integer limit, String extraWhere,
                                          AnalysisQuery q, DataPermissionCondition p) {
        return mapper.aggregate(table.getTableName(), selectExpr, groupExpr, orderExpr,
                limit, extraWhere, table.getDims(), q, p);
    }

    /** 时间粒度分组表达式（仅作用于已过滤的汇总行，不影响索引） */
    public static String granularityExpr(String granularity) {
        return switch (granularity == null ? "DAY" : granularity) {
            case "MONTH" -> "DATE_FORMAT(stat_date, '%Y-%m')";
            case "YEAR" -> "DATE_FORMAT(stat_date, '%Y')";
            case "QUARTER" -> "CONCAT(YEAR(stat_date), '-Q', QUARTER(stat_date))";
            case "WEEK" -> "DATE_FORMAT(stat_date, '%x-W%v')";
            default -> "DATE_FORMAT(stat_date, '%Y-%m-%d')";
        };
    }

    public static BigDecimal dec(Object v) {
        return v == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(v));
    }

    public static long lng(Object v) {
        return v == null ? 0L : new BigDecimal(String.valueOf(v)).longValue();
    }
}

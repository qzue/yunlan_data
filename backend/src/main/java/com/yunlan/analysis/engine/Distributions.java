package com.yunlan.analysis.engine;

import com.yunlan.analysis.vo.RankItemVO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.dec;

/**
 * 汇总行 -> 分布列表转换工具（占比统一保留两位小数百分比）
 */
public final class Distributions {

    private Distributions() {
    }

    /** defs: {mapKey, 展示名} */
    public static List<RankItemVO> fromSummary(Map<String, Object> summary, String[][] defs) {
        List<RankItemVO> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (String[] def : defs) {
            total = total.add(dec(summary.get(def[0])));
        }
        for (String[] def : defs) {
            RankItemVO vo = new RankItemVO();
            vo.setName(def[1]);
            vo.setValue(dec(summary.get(def[0])));
            vo.setRate(total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                    : vo.getValue().multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP));
            items.add(vo);
        }
        return items;
    }

    /** 给已有 value 列表补占比 */
    public static List<RankItemVO> fillRate(List<RankItemVO> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (RankItemVO item : items) {
            total = total.add(item.getValue() == null ? BigDecimal.ZERO : item.getValue());
        }
        for (RankItemVO item : items) {
            item.setRate(total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                    : item.getValue().multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP));
        }
        return items;
    }
}

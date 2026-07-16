package com.yunlan.analysis.mapper;

import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import org.apache.ibatis.annotations.Param;

import java.util.Map;
import java.util.List;

public interface DashboardMapper {

    /** 销售侧汇总：销售额/实收/退款/订单数（dws_sales_daily） */
    Map<String, Object> selectSalesSummary(@Param("q") AnalysisQuery q,
                                           @Param("p") DataPermissionCondition p);

    /** 线索侧汇总（dws_lead_daily） */
    Map<String, Object> selectLeadSummary(@Param("q") AnalysisQuery q,
                                          @Param("p") DataPermissionCondition p);

    /** 客户侧汇总（dws_customer_daily） */
    Map<String, Object> selectCustomerSummary(@Param("q") AnalysisQuery q,
                                              @Param("p") DataPermissionCondition p);

    /** 渠道成本汇总（dwd_channel_cost_detail，公司级指标不做人员权限过滤） */
    Map<String, Object> selectCostSummary(@Param("q") AnalysisQuery q);

    /** 销售额趋势 */
    List<TrendPointVO> selectSalesTrend(@Param("q") AnalysisQuery q,
                                        @Param("p") DataPermissionCondition p);

    /** 订单数趋势 */
    List<TrendPointVO> selectOrderTrend(@Param("q") AnalysisQuery q,
                                        @Param("p") DataPermissionCondition p);

    /** 线索趋势 */
    List<TrendPointVO> selectLeadTrend(@Param("q") AnalysisQuery q,
                                       @Param("p") DataPermissionCondition p);

    /** 客户趋势 */
    List<TrendPointVO> selectCustomerTrend(@Param("q") AnalysisQuery q,
                                           @Param("p") DataPermissionCondition p);

    /** 排行：rankBy = user / dept / channel / product */
    List<RankItemVO> selectRanking(@Param("q") AnalysisQuery q,
                                   @Param("p") DataPermissionCondition p,
                                   @Param("rankBy") String rankBy,
                                   @Param("limit") int limit);

    /** 漏斗汇总（dws_funnel_daily） */
    Map<String, Object> selectFunnelSummary(@Param("q") AnalysisQuery q,
                                            @Param("p") DataPermissionCondition p);
}

package com.yunlan.analysis.mapper;

import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 今日实时看板：直查 DWD 当日数据（当日数据量小，走时间索引）
 */
public interface RealtimeMapper {

    Map<String, Object> selectTodaySummary(@Param("p") DataPermissionCondition p);

    Map<String, Object> selectTodayLeadCustomer(@Param("p") DataPermissionCondition p);

    Map<String, Object> selectTodayCost();

    /** metric: sales(支付金额) / orders(订单数) */
    List<TrendPointVO> selectHourlySales(@Param("p") DataPermissionCondition p);

    List<TrendPointVO> selectHourlyOrders(@Param("p") DataPermissionCondition p);

    List<TrendPointVO> selectHourlyLeads(@Param("p") DataPermissionCondition p);

    List<RankItemVO> selectTodayUserRanking(@Param("p") DataPermissionCondition p,
                                            @Param("limit") int limit);

    List<RankItemVO> selectTodayChannelRanking(@Param("p") DataPermissionCondition p,
                                               @Param("limit") int limit);

    List<RankItemVO> selectTodayProductRanking(@Param("p") DataPermissionCondition p,
                                               @Param("limit") int limit);
}

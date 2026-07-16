package com.yunlan.analysis.mapper;

import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.SalesDetailVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface SalesMapper {

    Map<String, Object> selectSummary(@Param("q") AnalysisQuery q,
                                      @Param("p") DataPermissionCondition p);

    List<TrendPointVO> selectTrend(@Param("q") AnalysisQuery q,
                                   @Param("p") DataPermissionCondition p);

    List<RankItemVO> selectUserRanking(@Param("q") AnalysisQuery q,
                                       @Param("p") DataPermissionCondition p,
                                       @Param("limit") int limit);

    List<RankItemVO> selectDeptRanking(@Param("q") AnalysisQuery q,
                                       @Param("p") DataPermissionCondition p,
                                       @Param("limit") int limit);

    /** 支付方式金额分布（dws_order_daily 五种支付方式金额列） */
    Map<String, Object> selectPayMethodSummary(@Param("q") AnalysisQuery q,
                                               @Param("p") DataPermissionCondition p);

    long countDetail(@Param("q") AnalysisQuery q,
                     @Param("p") DataPermissionCondition p);

    /** 明细分页（DWD，稳定排序） */
    List<SalesDetailVO> selectDetailPage(@Param("q") AnalysisQuery q,
                                         @Param("p") DataPermissionCondition p,
                                         @Param("showPhone") boolean showPhone);

    /** 导出游标查询：id > lastId 分批拉取 */
    List<SalesDetailVO> selectDetailCursor(@Param("q") AnalysisQuery q,
                                           @Param("p") DataPermissionCondition p,
                                           @Param("showPhone") boolean showPhone,
                                           @Param("lastId") long lastId,
                                           @Param("batchSize") int batchSize);
}

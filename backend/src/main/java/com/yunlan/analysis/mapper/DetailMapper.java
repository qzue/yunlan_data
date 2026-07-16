package com.yunlan.analysis.mapper;

import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.CustomerDetailVO;
import com.yunlan.analysis.vo.LeadDetailVO;
import com.yunlan.analysis.vo.RefundDetailVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 线索 / 客户 / 退款明细分页与导出游标查询
 */
public interface DetailMapper {

    long countLead(@Param("q") AnalysisQuery q, @Param("p") DataPermissionCondition p);

    List<LeadDetailVO> selectLeadPage(@Param("q") AnalysisQuery q,
                                      @Param("p") DataPermissionCondition p,
                                      @Param("showPhone") boolean showPhone);

    List<LeadDetailVO> selectLeadCursor(@Param("q") AnalysisQuery q,
                                        @Param("p") DataPermissionCondition p,
                                        @Param("showPhone") boolean showPhone,
                                        @Param("lastId") long lastId,
                                        @Param("batchSize") int batchSize);

    long countCustomer(@Param("q") AnalysisQuery q, @Param("p") DataPermissionCondition p);

    List<CustomerDetailVO> selectCustomerPage(@Param("q") AnalysisQuery q,
                                              @Param("p") DataPermissionCondition p,
                                              @Param("showPhone") boolean showPhone);

    List<CustomerDetailVO> selectCustomerCursor(@Param("q") AnalysisQuery q,
                                                @Param("p") DataPermissionCondition p,
                                                @Param("showPhone") boolean showPhone,
                                                @Param("lastId") long lastId,
                                                @Param("batchSize") int batchSize);

    long countRefund(@Param("q") AnalysisQuery q, @Param("p") DataPermissionCondition p);

    List<RefundDetailVO> selectRefundPage(@Param("q") AnalysisQuery q,
                                          @Param("p") DataPermissionCondition p);

    List<RefundDetailVO> selectRefundCursor(@Param("q") AnalysisQuery q,
                                            @Param("p") DataPermissionCondition p,
                                            @Param("lastId") long lastId,
                                            @Param("batchSize") int batchSize);

    // ===== 明细表分桶分布（DWS 无法承载的区间统计） =====

    /** 订单金额区间分布（dwd_order_detail，按 pay_amount 分桶） */
    List<com.yunlan.analysis.vo.RankItemVO> selectOrderAmountRange(
            @Param("q") AnalysisQuery q, @Param("p") DataPermissionCondition p);

    /** 首次响应时长分布（dwd_lead_detail 分桶） */
    List<com.yunlan.analysis.vo.RankItemVO> selectLeadFirstResponseDistribution(
            @Param("q") AnalysisQuery q, @Param("p") DataPermissionCondition p);

    /** 客户字段分布：field 仅允许 customer_status / customer_level / intention_level（Java 侧白名单校验） */
    List<com.yunlan.analysis.vo.RankItemVO> selectCustomerFieldDistribution(
            @Param("q") AnalysisQuery q, @Param("p") DataPermissionCondition p,
            @Param("field") String field);

    /** 客户价值分层（按累计实付金额分桶） */
    List<com.yunlan.analysis.vo.RankItemVO> selectCustomerValueSegmentation(
            @Param("q") AnalysisQuery q, @Param("p") DataPermissionCondition p);

    /** 退款金额区间分布 */
    List<com.yunlan.analysis.vo.RankItemVO> selectRefundAmountRange(
            @Param("q") AnalysisQuery q, @Param("p") DataPermissionCondition p);
}

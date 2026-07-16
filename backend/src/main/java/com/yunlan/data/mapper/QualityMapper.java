package com.yunlan.data.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 数据质量扫描：INSERT IGNORE 入库（同一记录同一问题只告警一次）
 */
public interface QualityMapper {

    int scanOrderIssues();

    int scanLeadIssues();

    int scanDuplicateLeadPhones();

    List<Map<String, Object>> selectSummary();

    List<Map<String, Object>> selectIssues(@Param("issueType") String issueType,
                                           @Param("fixStatus") Integer fixStatus,
                                           @Param("limit") int limit);

    int updateFixStatus(@Param("id") Long id, @Param("fixStatus") int fixStatus,
                        @Param("userId") Long userId);
}

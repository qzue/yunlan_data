package com.yunlan.data.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 导入落库：批量写 ODS 原始层 + DWD 明细层，判重查询
 */
public interface ImportMapper {

    List<String> selectExistingOrderNos(@Param("orderNos") List<String> orderNos);

    List<String> selectExistingLeadPhones(@Param("phones") List<String> phones);

    int batchInsertOdsLead(@Param("rows") List<Map<String, Object>> rows);

    int batchInsertDwdLead(@Param("rows") List<Map<String, Object>> rows);

    int batchInsertOdsOrder(@Param("rows") List<Map<String, Object>> rows);

    int batchInsertDwdOrder(@Param("rows") List<Map<String, Object>> rows);

    int batchInsertOdsCost(@Param("rows") List<Map<String, Object>> rows);

    /** 渠道成本按 (channel_id, cost_date) 幂等覆盖 */
    int upsertDwdCost(@Param("rows") List<Map<String, Object>> rows);
}

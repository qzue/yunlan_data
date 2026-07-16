package com.yunlan.data.mapper;

import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
 * DWS 日汇总重算：每张表 = 先删目标日期区间，再从 DWD 按业务时间口径 INSERT SELECT。
 * 全部按 [start, end] 闭区间（stat_date），幂等可重跑。
 */
public interface SummaryMapper {

    int deleteRange(@Param("table") String table,
                    @Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildSalesDaily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildOrderDaily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildLeadDaily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildCustomerDaily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildChannelFromOrders(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildChannelFromLeads(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildChannelFromCustomers(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildChannelFromCost(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildProductFromOrders(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildProductFromLeads(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildProductFromCustomers(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildTeamFromOrders(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildTeamFromLeads(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildTeamFromCustomers(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildRegionFromOrders(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildRegionFromLeads(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildRegionFromCustomers(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildRefundDaily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildFunnelFromLeadDaily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildFunnelFromCustomerDaily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildFunnelFromSalesDaily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    int rebuildFunnelFromCost(@Param("start") LocalDate start, @Param("end") LocalDate end);
}

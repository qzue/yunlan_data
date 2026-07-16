package com.yunlan.data.service;

import com.yunlan.data.mapper.SummaryMapper;
import com.yunlan.common.exception.BusinessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

/**
 * 汇总重建的独立事务边界。该 Bean 必须由其他 Bean 调用，避免同类自调用绕过 Spring 事务代理。
 */
@Service
@Slf4j
public class SummaryRebuildTransactionService {

    private static final String[] DWS_TABLES = {
            "dws_sales_daily", "dws_order_daily", "dws_lead_daily", "dws_customer_daily",
            "dws_channel_daily", "dws_product_daily", "dws_team_daily", "dws_region_daily",
            "dws_refund_daily", "dws_funnel_daily"
    };

    private final SummaryMapper summaryMapper;
    private final JdbcTemplate jdbcTemplate;

    public SummaryRebuildTransactionService(SummaryMapper summaryMapper, JdbcTemplate jdbcTemplate) {
        this.summaryMapper = summaryMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(rollbackFor = Exception.class)
    public int rebuild(LocalDate start, LocalDate end) {
        Integer acquired = jdbcTemplate.queryForObject(
                "SELECT GET_LOCK(?, 0)", Integer.class, "yunlan:summary-rebuild");
        if (acquired == null || acquired != 1) {
            throw new BusinessException("数据库汇总锁正在被其他任务占用");
        }
        boolean releaseAfterCompletion = TransactionSynchronizationManager.isSynchronizationActive();
        if (releaseAfterCompletion) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    releaseDatabaseLock();
                }
            });
        }
        try {
            return doRebuild(start, end);
        } finally {
            if (!releaseAfterCompletion) releaseDatabaseLock();
        }
    }

    private void releaseDatabaseLock() {
        try {
            jdbcTemplate.queryForObject(
                    "SELECT RELEASE_LOCK(?)", Integer.class, "yunlan:summary-rebuild");
        } catch (Exception e) {
            log.warn("数据库汇总锁显式释放失败，将在连接关闭时自动释放: {}", e.getMessage());
        }
    }

    private int doRebuild(LocalDate start, LocalDate end) {
        for (String table : DWS_TABLES) {
            summaryMapper.deleteRange(table, start, end);
        }
        int rows = 0;
        rows += summaryMapper.rebuildSalesDaily(start, end);
        rows += summaryMapper.rebuildOrderDaily(start, end);
        rows += summaryMapper.rebuildLeadDaily(start, end);
        rows += summaryMapper.rebuildCustomerDaily(start, end);
        rows += summaryMapper.rebuildChannelFromOrders(start, end);
        rows += summaryMapper.rebuildChannelFromLeads(start, end);
        rows += summaryMapper.rebuildChannelFromCustomers(start, end);
        rows += summaryMapper.rebuildChannelFromCost(start, end);
        rows += summaryMapper.rebuildProductFromOrders(start, end);
        rows += summaryMapper.rebuildProductFromLeads(start, end);
        rows += summaryMapper.rebuildProductFromCustomers(start, end);
        rows += summaryMapper.rebuildTeamFromOrders(start, end);
        rows += summaryMapper.rebuildTeamFromLeads(start, end);
        rows += summaryMapper.rebuildTeamFromCustomers(start, end);
        rows += summaryMapper.rebuildRegionFromOrders(start, end);
        rows += summaryMapper.rebuildRegionFromLeads(start, end);
        rows += summaryMapper.rebuildRegionFromCustomers(start, end);
        rows += summaryMapper.rebuildRefundDaily(start, end);
        rows += summaryMapper.rebuildFunnelFromLeadDaily(start, end);
        rows += summaryMapper.rebuildFunnelFromCustomerDaily(start, end);
        rows += summaryMapper.rebuildFunnelFromSalesDaily(start, end);
        rows += summaryMapper.rebuildFunnelFromCost(start, end);
        return rows;
    }
}

package com.yunlan.data.service;

import com.yunlan.data.mapper.SummaryMapper;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import java.lang.reflect.Method;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SummaryRebuildTransactionServiceTest {

    @Test
    void rebuildHasPublicTransactionalBoundaryAndDeletesBeforeInserts() throws Exception {
        Method method = SummaryRebuildTransactionService.class
                .getMethod("rebuild", LocalDate.class, LocalDate.class);
        assertNotNull(method.getAnnotation(Transactional.class));

        SummaryMapper mapper = mock(SummaryMapper.class);
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject("SELECT GET_LOCK(?, 0)", Integer.class,
                "yunlan:summary-rebuild")).thenReturn(1);
        LocalDate date = LocalDate.of(2026, 7, 13);
        new SummaryRebuildTransactionService(mapper, jdbcTemplate).rebuild(date, date);

        var order = inOrder(mapper);
        order.verify(mapper).deleteRange("dws_sales_daily", date, date);
        order.verify(mapper).deleteRange("dws_order_daily", date, date);
        order.verify(mapper).deleteRange("dws_lead_daily", date, date);
        order.verify(mapper).deleteRange("dws_customer_daily", date, date);
        order.verify(mapper).deleteRange("dws_channel_daily", date, date);
        order.verify(mapper).deleteRange("dws_product_daily", date, date);
        order.verify(mapper).deleteRange("dws_team_daily", date, date);
        order.verify(mapper).deleteRange("dws_region_daily", date, date);
        order.verify(mapper).deleteRange("dws_refund_daily", date, date);
        order.verify(mapper).deleteRange("dws_funnel_daily", date, date);
        order.verify(mapper).rebuildSalesDaily(date, date);
    }
}

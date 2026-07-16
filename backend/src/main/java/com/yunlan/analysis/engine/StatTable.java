package com.yunlan.analysis.engine;

import lombok.Getter;

import java.util.Set;

/**
 * 统计表白名单：通用引擎只允许查询这里登记的表。
 * dims 声明该表支持的业务筛选维度（决定 XML 中哪些 q.* 过滤条件生效）。
 * 所有 DWS 表都含 dept_id / sales_user_id，数据权限过滤恒定生效。
 */
@Getter
public enum StatTable {

    SALES_DAILY("dws_sales_daily", Set.of("channel", "product")),
    ORDER_DAILY("dws_order_daily", Set.of("channel", "product")),
    LEAD_DAILY("dws_lead_daily", Set.of("channel", "product")),
    CUSTOMER_DAILY("dws_customer_daily", Set.of("channel", "product")),
    CHANNEL_DAILY("dws_channel_daily", Set.of("channel", "product", "channelType")),
    PRODUCT_DAILY("dws_product_daily", Set.of("channel", "product", "productCategory")),
    TEAM_DAILY("dws_team_daily", Set.of()),
    REGION_DAILY("dws_region_daily", Set.of("channel", "product", "province", "city")),
    REFUND_DAILY("dws_refund_daily", Set.of("channel", "product")),
    FUNNEL_DAILY("dws_funnel_daily", Set.of("channel", "product"));

    private final String tableName;
    private final Set<String> dims;

    StatTable(String tableName, Set<String> dims) {
        this.tableName = tableName;
        this.dims = dims;
    }
}

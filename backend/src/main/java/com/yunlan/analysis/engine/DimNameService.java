package com.yunlan.analysis.engine;

import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.system.mapper.CommonMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 维度 ID -> 名称解析（DWS 部分表不冗余名称列，分组结果需回填名称）。
 * 维度表数据量小，整表加载 + 5 分钟内存缓存。
 */
@Service
public class DimNameService {

    private static final long TTL_MILLIS = 5 * 60 * 1000L;
    private static final Map<Integer, String> CHANNEL_TYPE_NAMES = Map.of(
            1, "内容平台", 2, "搜索投放", 3, "私域渠道", 4, "人工导入",
            5, "转介绍", 6, "线下活动", 7, "电话渠道", 8, "表单渠道", 99, "其他");
    private static final Map<Integer, String> REFUND_REASON_NAMES = Map.of(
            1, "价格因素", 2, "课程质量", 3, "服务态度", 4, "个人原因",
            5, "重复购买", 6, "误购", 99, "其他");

    private final CommonMapper commonMapper;
    private final AtomicLong loadedAt = new AtomicLong(0);
    private volatile Map<Long, String> channels = Map.of();
    private volatile Map<Long, String> products = Map.of();
    private volatile Map<Long, String> salesUsers = Map.of();
    private volatile Map<Long, String> depts = Map.of();
    private volatile Map<String, Long> channelIds = Map.of();
    private volatile Map<String, Long> productIds = Map.of();

    public DimNameService(CommonMapper commonMapper) {
        this.commonMapper = commonMapper;
    }

    private void ensureLoaded() {
        long now = System.currentTimeMillis();
        if (now - loadedAt.get() < TTL_MILLIS) {
            return;
        }
        synchronized (this) {
            if (now - loadedAt.get() < TTL_MILLIS) {
                return;
            }
            channels = toMap(commonMapper.selectAllChannelNames());
            products = toMap(commonMapper.selectAllProductNames());
            salesUsers = toMap(commonMapper.selectAllSalesUserNames());
            depts = toMap(commonMapper.selectAllDeptNames());
            channelIds = reverse(channels);
            productIds = reverse(products);
            loadedAt.set(now);
        }
    }

    private Map<Long, String> toMap(List<Map<String, Object>> rows) {
        Map<Long, String> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            map.put(Long.valueOf(String.valueOf(row.get("id"))), String.valueOf(row.get("name")));
        }
        return map;
    }

    private Map<String, Long> reverse(Map<Long, String> map) {
        Map<String, Long> result = new HashMap<>();
        map.forEach((id, name) -> result.put(name, id));
        return result;
    }

    /** 渠道名称 -> ID（导入校验用），不存在返回 null */
    public Long channelIdByName(String name) {
        ensureLoaded();
        return channelIds.get(name);
    }

    /** 课程名称 -> ID（导入校验用），不存在返回 null */
    public Long productIdByName(String name) {
        ensureLoaded();
        return productIds.get(name);
    }

    public String channel(long id) {
        ensureLoaded();
        return channels.getOrDefault(id, "未知渠道");
    }

    public String product(long id) {
        ensureLoaded();
        return products.getOrDefault(id, "未知课程");
    }

    public String salesUser(long id) {
        ensureLoaded();
        return salesUsers.getOrDefault(id, "未分配");
    }

    public String dept(long id) {
        ensureLoaded();
        return depts.getOrDefault(id, "未知部门");
    }

    public static String channelType(int type) {
        return CHANNEL_TYPE_NAMES.getOrDefault(type, "其他");
    }

    public static String refundReason(int type) {
        return REFUND_REASON_NAMES.getOrDefault(type, "其他");
    }

    /** 将 groupAgg 按 ID 分组的结果名称回填：resolver 类型 channel/product/user/dept */
    public List<RankItemVO> resolve(List<RankItemVO> items, String type) {
        for (RankItemVO item : items) {
            long id;
            try {
                id = Long.parseLong(item.getName());
            } catch (NumberFormatException e) {
                continue;
            }
            item.setName(switch (type) {
                case "channel" -> channel(id);
                case "product" -> product(id);
                case "user" -> salesUser(id);
                case "dept" -> dept(id);
                case "channelType" -> channelType((int) id);
                case "refundReason" -> refundReason((int) id);
                default -> item.getName();
            });
        }
        return items;
    }
}

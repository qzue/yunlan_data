package com.yunlan.analysis.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 大屏快照：ads_bigscreen_summary（模块化 JSON，按天 + 模块 upsert）
 */
public interface BigscreenMapper {

    @Select("SELECT module_code AS moduleCode, payload, refresh_time AS refreshTime "
            + "FROM ads_bigscreen_summary WHERE stat_date = CURDATE() AND deleted = 0")
    List<Map<String, Object>> selectToday();

    @Insert("INSERT INTO ads_bigscreen_summary (stat_date, module_code, payload, refresh_time) "
            + "VALUES (CURDATE(), #{moduleCode}, #{payload}, NOW()) "
            + "ON DUPLICATE KEY UPDATE payload = VALUES(payload), refresh_time = NOW()")
    int upsert(@Param("moduleCode") String moduleCode, @Param("payload") String payload);
}

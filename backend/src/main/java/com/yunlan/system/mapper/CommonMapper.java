package com.yunlan.system.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 通用下拉选项 / 字典查询
 */
public interface CommonMapper {

    @Select("SELECT id, channel_name AS name, channel_type AS type FROM dim_channel "
            + "WHERE deleted = 0 AND status = 1 ORDER BY sort_order")
    List<Map<String, Object>> selectChannelOptions();

    @Select("SELECT id, product_name AS name, product_category AS category FROM dim_product "
            + "WHERE deleted = 0 AND status = 1 ORDER BY sort_order")
    List<Map<String, Object>> selectProductOptions();

    @Select("<script>SELECT id, dept_name AS name, parent_id AS parentId FROM sys_dept "
            + "WHERE deleted = 0 AND status = 1 "
            + "<if test='deptIds != null and deptIds.size() > 0'>"
            + "AND id IN <foreach collection='deptIds' item='i' open='(' separator=',' close=')'>#{i}</foreach>"
            + "</if> ORDER BY sort_order</script>")
    List<Map<String, Object>> selectDeptOptions(@Param("deptIds") List<Long> deptIds);

    @Select("<script>SELECT u.user_id AS id, u.real_name AS name, u.dept_id AS deptId, u.dept_name AS deptName "
            + "FROM dim_sales_user u WHERE u.deleted = 0 AND u.status = 1 "
            + "<if test='deptIds != null and deptIds.size() > 0'>"
            + "AND u.dept_id IN <foreach collection='deptIds' item='i' open='(' separator=',' close=')'>#{i}</foreach>"
            + "</if>"
            + "<if test='userId != null'>AND u.user_id = #{userId}</if>"
            + " ORDER BY u.dept_id, u.user_id</script>")
    List<Map<String, Object>> selectSalesUserOptions(@Param("deptIds") List<Long> deptIds,
                                                     @Param("userId") Long userId);

    @Select("SELECT u.user_id AS id, u.real_name AS name, u.dept_id AS deptId, u.dept_name AS deptName "
            + "FROM dim_sales_user u WHERE u.user_id = #{userId} AND u.deleted = 0 AND u.status = 1")
    Map<String, Object> selectSalesUserById(@Param("userId") Long userId);

    @Select("SELECT dict_value AS value, dict_label AS label, css_class AS cssClass FROM sys_dict_data "
            + "WHERE dict_type = #{dictType} AND status = 1 AND deleted = 0 ORDER BY sort_order")
    List<Map<String, Object>> selectDictData(@Param("dictType") String dictType);

    @Select("SELECT province_code AS code, province_name AS name FROM dim_region "
            + "WHERE region_level = 1 AND status = 1 AND deleted = 0 ORDER BY sort_order")
    List<Map<String, Object>> selectProvinceOptions();

    // ===== 名称解析（含停用维度，历史数据仍可统计） =====

    @Select("SELECT id, channel_name AS name FROM dim_channel WHERE deleted = 0")
    List<Map<String, Object>> selectAllChannelNames();

    @Select("SELECT id, product_name AS name FROM dim_product WHERE deleted = 0")
    List<Map<String, Object>> selectAllProductNames();

    @Select("SELECT user_id AS id, real_name AS name FROM dim_sales_user WHERE deleted = 0")
    List<Map<String, Object>> selectAllSalesUserNames();

    @Select("SELECT id, dept_name AS name FROM sys_dept WHERE deleted = 0")
    List<Map<String, Object>> selectAllDeptNames();
}

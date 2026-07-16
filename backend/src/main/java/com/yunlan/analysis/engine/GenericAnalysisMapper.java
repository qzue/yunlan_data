package com.yunlan.analysis.engine;

import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.common.datapermission.DataPermissionCondition;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 通用统计查询 Mapper。
 * 安全约束：table / selectExpr / groupExpr / orderExpr / extraWhere 一律来自
 * Java 常量（StatTable 白名单 + 各模块 Service 内的固定表达式），绝不接收用户输入；
 * 用户输入只通过 #{q.*} 参数绑定进入 SQL。
 */
public interface GenericAnalysisMapper {

    List<Map<String, Object>> aggregate(@Param("table") String table,
                                        @Param("selectExpr") String selectExpr,
                                        @Param("groupExpr") String groupExpr,
                                        @Param("orderExpr") String orderExpr,
                                        @Param("limit") Integer limit,
                                        @Param("extraWhere") String extraWhere,
                                        @Param("dims") Set<String> dims,
                                        @Param("q") AnalysisQuery q,
                                        @Param("p") DataPermissionCondition p);
}

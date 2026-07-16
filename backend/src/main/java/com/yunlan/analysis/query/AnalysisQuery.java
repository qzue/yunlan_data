package com.yunlan.analysis.query;

import com.yunlan.common.exception.BusinessException;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 统一分析查询参数（§34）
 * startDate/endDate 为空默认最近 30 天；明细查询使用 startTime/endTime（右开区间）
 */
@Data
public class AnalysisQuery {

    private LocalDate startDate;
    private LocalDate endDate;
    /** DAY/WEEK/MONTH/QUARTER/YEAR */
    private String timeGranularity = "DAY";
    private Long channelId;
    private Integer channelType;
    private Long productId;
    private String productCategory;
    private Long salesUserId;
    private Long deptId;
    private String province;
    private String city;
    private Integer orderStatus;
    private Integer payStatus;
    private Integer payMethod;
    private Integer leadStatus;
    private Integer customerStatus;
    private String intentionLevel;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Boolean includeCompare = false;
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    /** 明细表时间过滤（右开区间），由 normalize() 生成 */
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public void normalize() {
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (startDate == null) {
            startDate = endDate.minusDays(29);
        }
        if (startDate.isAfter(endDate)) {
            throw new BusinessException("开始时间不能大于结束时间");
        }
        startTime = startDate.atStartOfDay();
        endTime = endDate.plusDays(1).atStartOfDay();
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100;
        }
    }

    public int offset() {
        return (pageNum - 1) * pageSize;
    }
}

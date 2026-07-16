package com.yunlan.analysis.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.yunlan.analysis.mapper.SalesMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.SalesDetailVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.datapermission.DataPermissionService;
import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.result.PageResult;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.common.util.MathUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SalesService {

    private static final int EXPORT_BATCH_SIZE = 2000;
    private static final String PHONE_PERMISSION = "data:sensitive:phone:view";

    private final SalesMapper salesMapper;
    private final DataPermissionService dataPermissionService;
    private final long syncExportMaxRows;

    public SalesService(SalesMapper salesMapper, DataPermissionService dataPermissionService,
                        @Value("${yunlan.export.sync-max-rows}") long syncExportMaxRows) {
        this.salesMapper = salesMapper;
        this.dataPermissionService = dataPermissionService;
        this.syncExportMaxRows = syncExportMaxRows;
    }

    public Map<String, Object> summary(AnalysisQuery q) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        Map<String, Object> raw = salesMapper.selectSummary(q, p);
        Map<String, Object> result = new HashMap<>(raw);
        BigDecimal payAmount = dec(raw.get("payAmount"));
        BigDecimal refundAmount = dec(raw.get("refundAmount"));
        BigDecimal actualAmount = dec(raw.get("actualAmount"));
        long paidOrderCount = Long.parseLong(String.valueOf(raw.getOrDefault("paidOrderCount", 0)));
        result.put("avgOrderAmount", MathUtil.avg(actualAmount, paidOrderCount));
        result.put("refundRate", MathUtil.rate(refundAmount, payAmount));
        return result;
    }

    public List<TrendPointVO> trend(AnalysisQuery q) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        return salesMapper.selectTrend(q, p);
    }

    public List<RankItemVO> userRanking(AnalysisQuery q) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        return salesMapper.selectUserRanking(q, p, 20);
    }

    public List<RankItemVO> deptRanking(AnalysisQuery q) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        return salesMapper.selectDeptRanking(q, p, 20);
    }

    public List<Map<String, Object>> payMethodDistribution(AnalysisQuery q) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        Map<String, Object> m = salesMapper.selectPayMethodSummary(q, p);
        String[][] items = {{"wechat", "微信"}, {"alipay", "支付宝"}, {"bank", "银行卡"},
                {"publicTransfer", "对公转账"}, {"cash", "现金"}};
        BigDecimal total = BigDecimal.ZERO;
        for (String[] item : items) {
            total = total.add(dec(m.get(item[0])));
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (String[] item : items) {
            BigDecimal value = dec(m.get(item[0]));
            Map<String, Object> row = new HashMap<>();
            row.put("name", item[1]);
            row.put("value", value);
            row.put("rate", MathUtil.rate(value, total));
            result.add(row);
        }
        return result;
    }

    public PageResult<SalesDetailVO> list(AnalysisQuery q) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        boolean showPhone = SecurityUtil.getLoginUser().hasPermission(PHONE_PERMISSION);
        long total = salesMapper.countDetail(q, p);
        List<SalesDetailVO> records = total == 0 ? List.of()
                : salesMapper.selectDetailPage(q, p, showPhone);
        return new PageResult<>(total, records);
    }

    /** 同步流式导出：游标分批查询写入，空数据也输出表头 */
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        boolean showPhone = SecurityUtil.getLoginUser().hasPermission(PHONE_PERMISSION);

        long total = salesMapper.countDetail(q, p);
        if (total > syncExportMaxRows) {
            throw new BusinessException("导出数据超过 " + syncExportMaxRows + " 行，请缩小时间范围");
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("销售明细导出", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition",
                "attachment;filename*=utf-8''" + fileName + ".xlsx");

        try (ExcelWriter writer = EasyExcel.write(response.getOutputStream(), SalesDetailVO.class).build()) {
            WriteSheet sheet = EasyExcel.writerSheet("销售明细").build();
            long lastId = 0;
            while (true) {
                List<SalesDetailVO> batch =
                        salesMapper.selectDetailCursor(q, p, showPhone, lastId, EXPORT_BATCH_SIZE);
                writer.write(batch, sheet);
                if (batch.size() < EXPORT_BATCH_SIZE) {
                    break;
                }
                lastId = batch.get(batch.size() - 1).getId();
            }
        }
    }

    private BigDecimal dec(Object v) {
        return v == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(v));
    }
}

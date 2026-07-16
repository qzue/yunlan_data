package com.yunlan.common.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.LongFunction;

/**
 * Excel 导出工具：统一响应头 / 游标分批 / 空数据出表头
 */
public final class ExcelExportUtil {

    public static final int BATCH_SIZE = 2000;

    private ExcelExportUtil() {
    }

    public static void prepareResponse(HttpServletResponse response, String fileName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encoded + ".xlsx");
    }

    /**
     * 游标分批导出（VO 带 @ExcelProperty 注解）。
     * @param fetcher lastId -> 下一批数据（每批 BATCH_SIZE，返回不足一批表示结束）
     * @param idGetter 取该批最后一条的 id 作为下一次游标
     */
    public static <T> void writeByCursor(HttpServletResponse response, String fileName,
                                         Class<T> clazz, LongFunction<List<T>> fetcher,
                                         java.util.function.ToLongFunction<T> idGetter) throws IOException {
        prepareResponse(response, fileName);
        try (ExcelWriter writer = EasyExcel.write(response.getOutputStream(), clazz).build()) {
            WriteSheet sheet = EasyExcel.writerSheet(fileName).build();
            long lastId = 0;
            while (true) {
                List<T> batch = fetcher.apply(lastId);
                writer.write(batch, sheet);
                if (batch.size() < BATCH_SIZE) {
                    break;
                }
                lastId = idGetter.applyAsLong(batch.get(batch.size() - 1));
            }
        }
    }

    /** 动态表头导出（聚合分析结果，一次性数据量小） */
    public static void writeDynamic(HttpServletResponse response, String fileName,
                                    List<String> heads, List<List<Object>> rows) throws IOException {
        prepareResponse(response, fileName);
        List<List<String>> headList = heads.stream().map(List::of).toList();
        List<List<Object>> safeRows = rows.stream()
                .map(row -> row.stream().map(ExcelExportUtil::escapeFormula).toList())
                .toList();
        EasyExcel.write(response.getOutputStream())
                .head(headList)
                .sheet(fileName)
                .doWrite(safeRows);
    }

    /** 防止用户可控文本在 Excel 中被解释为公式。 */
    private static Object escapeFormula(Object value) {
        if (!(value instanceof String text) || text.isEmpty()) {
            return value;
        }
        char first = text.charAt(0);
        return first == '=' || first == '+' || first == '-' || first == '@'
                || first == '\t' || first == '\r' ? "'" + text : text;
    }
}

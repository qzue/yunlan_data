package com.yunlan.data.service;

import com.alibaba.excel.EasyExcel;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunlan.analysis.engine.DimNameService;
import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.security.LoginUser;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.datapermission.DataPermissionService;
import com.yunlan.common.util.MaskUtil;
import com.yunlan.data.entity.DataImportError;
import com.yunlan.data.entity.DataImportTask;
import com.yunlan.data.mapper.ImportCrudMapper;
import com.yunlan.data.mapper.ImportErrorMapper;
import com.yunlan.data.mapper.ImportMapper;
import com.yunlan.data.vo.ChannelCostImportRow;
import com.yunlan.data.vo.LeadImportRow;
import com.yunlan.data.vo.OrderImportRow;
import com.yunlan.system.mapper.CommonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Excel 导入链路：解析 → 行校验 → 判重 → 写 ODS + DWD → 更新任务 → 触发汇总重算。
 * 当前支持 LEAD / ORDER / CHANNEL_COST 三类，其余类型按同一框架扩展。
 */
@Slf4j
@Service
public class ImportService {

    public static final int MAX_ROWS = 5000;
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Map<String, String> INTENTION = Map.of("高", "HIGH", "中", "MIDDLE", "低", "LOW", "无", "NONE");
    private static final Map<String, Integer> ORDER_STATUS = Map.of(
            "待支付", 1, "已支付", 2, "已取消", 3, "已全额退款", 4, "部分退款", 5);
    private static final Map<String, Integer> PAY_METHOD = Map.of(
            "微信", 1, "支付宝", 2, "银行卡", 3, "对公转账", 4, "现金", 5);

    private final ImportMapper importMapper;
    private final ImportCrudMapper taskMapper;
    private final ImportErrorMapper errorMapper;
    private final DimNameService names;
    private final SummaryJobService summaryJobService;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;
    private final CommonMapper commonMapper;
    private final DataPermissionService dataPermissionService;

    public ImportService(ImportMapper importMapper, ImportCrudMapper taskMapper,
                         ImportErrorMapper errorMapper, DimNameService names,
                         SummaryJobService summaryJobService, ObjectMapper objectMapper,
                         PlatformTransactionManager transactionManager, CommonMapper commonMapper,
                         DataPermissionService dataPermissionService) {
        this.importMapper = importMapper;
        this.taskMapper = taskMapper;
        this.errorMapper = errorMapper;
        this.names = names;
        this.summaryJobService = summaryJobService;
        this.objectMapper = objectMapper;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.commonMapper = commonMapper;
        this.dataPermissionService = dataPermissionService;
    }

    /** 行校验中间结构 */
    static class RowContext {
        int rowNum;
        Object raw;
        Map<String, Object> data = new HashMap<>();
        List<DataImportError> errors = new ArrayList<>();
        LocalDate bizDate;

        boolean ok() {
            return errors.isEmpty();
        }
    }

    public DataImportTask importFile(String importType, MultipartFile file, LoginUser user,
                                     Long ownerSalesUserId) throws IOException {
        ImportOwner owner = resolveOwner(importType, user, ownerSalesUserId);
        DataImportTask task = new DataImportTask();
        task.setTaskNo("IMP" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        task.setImportType(importType);
        task.setFileName(file.getOriginalFilename());
        task.setStatus(1);
        task.setStartedTime(LocalDateTime.now());
        task.setOperatorId(user.getUserId());
        task.setOperatorName(user.getRealName());
        task.setSummaryRefreshed(0);
        taskMapper.insert(task);

        try {
            ImportResult result = switch (importType) {
                case "LEAD" -> importLeads(task, file, owner);
                case "ORDER" -> importOrders(task, file, owner);
                case "CHANNEL_COST" -> importCosts(task, file, user);
                default -> throw new BusinessException("暂不支持的导入类型: " + importType);
            };
            task.setTotalCount(result.total);
            task.setSuccessCount(result.success);
            task.setFailCount(result.fail);
            task.setDuplicateCount(result.duplicate);
            task.setStatus(result.fail == 0 ? 2 : (result.success > 0 ? 3 : 4));

            // 触发受影响日期区间的汇总重算（失败不影响导入结果）
            if (result.success > 0 && result.minDate != null) {
                try {
                    summaryJobService.rebuild(result.minDate, result.maxDate, 3, user.getUserId());
                    task.setSummaryRefreshed(1);
                } catch (Exception e) {
                    log.warn("导入后汇总重算失败（可手动重跑）: {}",
                            MaskUtil.maskSensitive(e.getMessage()));
                }
            }
        } catch (BusinessException e) {
            task.setStatus(4);
            task.setErrorMessage(MaskUtil.maskSensitive(e.getMessage()));
            throw e;
        } catch (Exception e) {
            task.setStatus(4);
            task.setErrorMessage(MaskUtil.maskSensitive(e.getMessage()));
            log.error("导入失败: {}", MaskUtil.maskSensitive(e.getMessage()));
            throw new BusinessException("导入失败: " + MaskUtil.maskSensitive(e.getMessage()));
        } finally {
            task.setFinishedTime(LocalDateTime.now());
            taskMapper.updateById(task);
        }
        return task;
    }

    record ImportResult(int total, int success, int fail, int duplicate,
                        LocalDate minDate, LocalDate maxDate) {
    }

    // ===== 线索导入 =====

    private ImportResult importLeads(DataImportTask task, MultipartFile file, ImportOwner owner) throws IOException {
        List<LeadImportRow> rows = EasyExcel.read(file.getInputStream())
                .head(LeadImportRow.class).sheet().doReadSync();
        checkRowLimit(rows.size());

        List<RowContext> contexts = new ArrayList<>();
        Set<String> phonesInFile = new HashSet<>();
        List<String> allPhones = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            LeadImportRow row = rows.get(i);
            RowContext ctx = newContext(task, i, row);
            requireText(ctx, "姓名", row.getLeadName());
            String phone = requirePhone(ctx, row.getPhone());
            Long channelId = requireChannel(ctx, row.getChannelName());
            Long productId = optionalProduct(ctx, row.getProductName());
            LocalDateTime sourceTime = requireDateTime(ctx, "线索时间", row.getSourceCreatedTime());
            if (phone != null && !phonesInFile.add(phone)) {
                addError(ctx, "手机号", "DUPLICATE", "文件内手机号重复: " + phone);
            }
            if (ctx.ok()) {
                allPhones.add(phone);
                ctx.bizDate = sourceTime.toLocalDate();
                Map<String, Object> d = ctx.data;
                d.put("leadNo", "LEAD" + task.getTaskNo().substring(3) + String.format("%05d", ctx.rowNum));
                d.put("leadName", row.getLeadName().trim());
                d.put("phone", phone);
                d.put("phoneMask", MaskUtil.maskPhone(phone));
                d.put("channelId", channelId);
                d.put("channelName", row.getChannelName().trim());
                d.put("productId", productId == null ? 0L : productId);
                d.put("productName", trimOrNull(row.getProductName()));
                fillOwner(d, owner);
                d.put("province", trimOrNull(row.getProvince()));
                d.put("city", trimOrNull(row.getCity()));
                boolean valid = !"否".equals(trimOrNull(row.getIsValid()));
                d.put("leadStatus", valid ? 2 : 3);
                d.put("isValidFlag", valid ? 1 : 0);
                d.put("isValid", trimOrNull(row.getIsValid()));
                d.put("intentionLevel", INTENTION.getOrDefault(trimOrNull(row.getIntentionLevel()), "MIDDLE"));
                d.put("firstContactMinutes", trimOrNull(row.getFirstContactMinutes()));
                d.put("firstContactMinutesInt", parseIntOrNull(row.getFirstContactMinutes()));
                d.put("sourceCreatedTime", row.getSourceCreatedTime());
                d.put("sourceTime", sourceTime);
            }
            contexts.add(ctx);
        }

        // 库内手机号判重（重复不导入，记为 duplicate）
        Set<String> existing = allPhones.isEmpty() ? Set.of()
                : new HashSet<>(importMapper.selectExistingLeadPhones(allPhones));
        int duplicate = 0;
        for (RowContext ctx : contexts) {
            if (ctx.ok() && existing.contains((String) ctx.data.get("phone"))) {
                addError(ctx, "手机号", "DUPLICATE", "系统中已存在该手机号线索");
                duplicate++;
            }
        }
        return persist(task, contexts, duplicate,
                valid -> {
                    importMapper.batchInsertOdsLead(valid);
                    importMapper.batchInsertDwdLead(valid);
                });
    }

    // ===== 订单导入 =====

    private ImportResult importOrders(DataImportTask task, MultipartFile file, ImportOwner owner) throws IOException {
        List<OrderImportRow> rows = EasyExcel.read(file.getInputStream())
                .head(OrderImportRow.class).sheet().doReadSync();
        checkRowLimit(rows.size());

        List<RowContext> contexts = new ArrayList<>();
        Set<String> orderNosInFile = new HashSet<>();
        List<String> allOrderNos = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            OrderImportRow row = rows.get(i);
            RowContext ctx = newContext(task, i, row);
            String orderNo = requireText(ctx, "订单编号", row.getOrderNo());
            requireText(ctx, "客户姓名", row.getCustomerName());
            String phone = requirePhone(ctx, row.getPhone());
            Long channelId = requireChannel(ctx, row.getChannelName());
            Long productId = optionalProduct(ctx, row.getProductName());
            BigDecimal orderAmount = requireAmount(ctx, "订单金额", row.getOrderAmount());
            BigDecimal payAmount = requireAmount(ctx, "支付金额", row.getPayAmount());
            BigDecimal refundAmount = optionalAmount(ctx, "退款金额", row.getRefundAmount());
            Integer status = ORDER_STATUS.get(trimOrNull(row.getOrderStatus()));
            if (status == null) {
                addError(ctx, "订单状态", "FORMAT", "订单状态不合法: " + row.getOrderStatus());
            }
            LocalDateTime orderTime = requireDateTime(ctx, "下单时间", row.getOrderTime());
            LocalDateTime payTime = optionalDateTime(ctx, "支付时间", row.getPayTime());
            if (payAmount != null && refundAmount != null && refundAmount.compareTo(payAmount) > 0) {
                addError(ctx, "退款金额", "RANGE", "退款金额不能大于支付金额");
            }
            if (orderTime != null && payTime != null && payTime.isBefore(orderTime)) {
                addError(ctx, "支付时间", "RANGE", "支付时间不能早于下单时间");
            }
            if (orderNo != null && !orderNosInFile.add(orderNo)) {
                addError(ctx, "订单编号", "DUPLICATE", "文件内订单编号重复: " + orderNo);
            }
            if (ctx.ok()) {
                allOrderNos.add(orderNo);
                ctx.bizDate = (payTime != null ? payTime : orderTime).toLocalDate();
                Map<String, Object> d = ctx.data;
                d.put("orderNo", orderNo);
                d.put("customerName", row.getCustomerName().trim());
                d.put("phone", phone);
                d.put("phoneMask", MaskUtil.maskPhone(phone));
                d.put("channelId", channelId);
                d.put("channelName", row.getChannelName().trim());
                d.put("productId", productId == null ? 0L : productId);
                d.put("productName", trimOrNull(row.getProductName()));
                fillOwner(d, owner);
                d.put("province", trimOrNull(row.getProvince()));
                d.put("city", trimOrNull(row.getCity()));
                d.put("orderAmount", row.getOrderAmount());
                d.put("payAmount", row.getPayAmount());
                d.put("refundAmount", row.getRefundAmount());
                d.put("orderAmountDec", orderAmount);
                d.put("payAmountDec", payAmount);
                BigDecimal refund = refundAmount == null ? BigDecimal.ZERO : refundAmount;
                d.put("refundAmountDec", refund);
                d.put("actualAmountDec", payAmount.subtract(refund));
                d.put("orderStatus", row.getOrderStatus());
                d.put("orderStatusInt", status);
                d.put("payStatusInt", derivePayStatus(status));
                d.put("payMethod", row.getPayMethod());
                d.put("payMethodInt", PAY_METHOD.getOrDefault(trimOrNull(row.getPayMethod()), 99));
                d.put("orderTime", row.getOrderTime());
                d.put("payTime", row.getPayTime());
                d.put("orderTimeDt", orderTime);
                d.put("payTimeDt", payTime);
            }
            contexts.add(ctx);
        }

        Set<String> existing = allOrderNos.isEmpty() ? Set.of()
                : new HashSet<>(importMapper.selectExistingOrderNos(allOrderNos));
        int duplicate = 0;
        for (RowContext ctx : contexts) {
            if (ctx.ok() && existing.contains((String) ctx.data.get("orderNo"))) {
                addError(ctx, "订单编号", "DUPLICATE", "系统中已存在该订单编号");
                duplicate++;
            }
        }
        return persist(task, contexts, duplicate,
                valid -> {
                    importMapper.batchInsertOdsOrder(valid);
                    importMapper.batchInsertDwdOrder(valid);
                });
    }

    // ===== 渠道成本导入 =====

    private ImportResult importCosts(DataImportTask task, MultipartFile file, LoginUser user) throws IOException {
        List<ChannelCostImportRow> rows = EasyExcel.read(file.getInputStream())
                .head(ChannelCostImportRow.class).sheet().doReadSync();
        checkRowLimit(rows.size());

        List<RowContext> contexts = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            ChannelCostImportRow row = rows.get(i);
            RowContext ctx = newContext(task, i, row);
            Long channelId = requireChannel(ctx, row.getChannelName());
            LocalDate costDate = requireDate(ctx, "成本日期", row.getCostDate());
            BigDecimal costAmount = requireAmount(ctx, "成本金额", row.getCostAmount());
            if (ctx.ok()) {
                ctx.bizDate = costDate;
                Map<String, Object> d = ctx.data;
                d.put("channelId", channelId);
                d.put("channelName", row.getChannelName().trim());
                d.put("costDate", row.getCostDate());
                d.put("costDateD", costDate);
                d.put("costAmount", row.getCostAmount());
                d.put("costAmountDec", costAmount);
                d.put("impressionCount", row.getImpressionCount());
                d.put("impressionCountL", parseLongOrZero(row.getImpressionCount()));
                d.put("clickCount", row.getClickCount());
                d.put("clickCountL", parseLongOrZero(row.getClickCount()));
                d.put("formCount", row.getFormCount());
                d.put("formCountI", parseLongOrZero(row.getFormCount()));
                d.put("leadsCount", row.getLeadsCount());
                d.put("leadsCountI", parseLongOrZero(row.getLeadsCount()));
                d.put("operatorId", task.getOperatorId());
            }
            contexts.add(ctx);
        }
        return persist(task, contexts, 0,
                valid -> {
                    importMapper.batchInsertOdsCost(valid);
                    importMapper.upsertDwdCost(valid);
                });
    }

    // ===== 公共流程 =====

    ImportResult persist(DataImportTask task, List<RowContext> contexts, int duplicate,
                         java.util.function.Consumer<List<Map<String, Object>>> writer) {
        List<Map<String, Object>> valid = new ArrayList<>();
        List<DataImportError> errors = new ArrayList<>();
        LocalDate min = null;
        LocalDate max = null;
        for (RowContext ctx : contexts) {
            if (ctx.ok()) {
                valid.add(ctx.data);
                if (ctx.bizDate != null) {
                    min = min == null || ctx.bizDate.isBefore(min) ? ctx.bizDate : min;
                    max = max == null || ctx.bizDate.isAfter(max) ? ctx.bizDate : max;
                }
            } else {
                errors.addAll(ctx.errors);
            }
        }
        // ODS、DWD 与错误明细必须原子写入；汇总重算在此事务提交后单独执行。
        transactionTemplate.executeWithoutResult(status -> {
            for (int i = 0; i < valid.size(); i += 500) {
                writer.accept(valid.subList(i, Math.min(i + 500, valid.size())));
            }
            for (DataImportError error : errors) {
                errorMapper.insert(error);
            }
        });
        return new ImportResult(contexts.size(), valid.size(), contexts.size() - valid.size(), duplicate, min, max);
    }

    private RowContext newContext(DataImportTask task, int index, Object raw) {
        RowContext ctx = new RowContext();
        ctx.rowNum = index + 2; // Excel 行号（1 为表头）
        ctx.raw = raw;
        ctx.data.put("taskId", task.getId());
        ctx.data.put("rowNum", ctx.rowNum);
        ctx.data.put("operatorId", task.getOperatorId());
        try {
            ctx.data.put("rawJson", objectMapper.writeValueAsString(raw));
        } catch (Exception e) {
            ctx.data.put("rawJson", null);
        }
        // errors 复用 taskId/rowNum
        return ctx;
    }

    /** 归属模型：销售只能导入本人名下；其他导入人员必须显式选择权限范围内的有效销售。 */
    private ImportOwner resolveOwner(String importType, LoginUser user, Long requestedOwnerId) {
        if ("CHANNEL_COST".equals(importType)) {
            return null;
        }
        Long ownerId = user.getRoles() != null && user.getRoles().contains("SALES")
                ? user.getUserId() : requestedOwnerId;
        if (ownerId == null) {
            throw new BusinessException("导入线索或订单时必须选择数据归属销售");
        }
        Map<String, Object> row = commonMapper.selectSalesUserById(ownerId);
        if (row == null) {
            throw new BusinessException("数据归属销售不存在或已停用");
        }
        Long deptId = Long.valueOf(String.valueOf(row.get("deptId")));
        DataPermissionCondition permission = dataPermissionService.build(null, ownerId);
        boolean allowed = Boolean.TRUE.equals(permission.getAllData())
                || (permission.getSalesUserIds() != null && permission.getSalesUserIds().contains(ownerId)
                    && (permission.getDeptIds() == null || permission.getDeptIds().contains(deptId)));
        if (!allowed) {
            throw new org.springframework.security.access.AccessDeniedException("不能将数据导入到权限范围外的销售名下");
        }
        return new ImportOwner(ownerId, String.valueOf(row.get("name")), deptId,
                row.get("deptName") == null ? names.dept(deptId) : String.valueOf(row.get("deptName")));
    }

    private void fillOwner(Map<String, Object> d, ImportOwner owner) {
        d.put("salesUserId", owner.salesUserId());
        d.put("salesUserName", owner.salesUserName());
        d.put("deptId", owner.deptId());
        d.put("deptName", owner.deptName());
    }

    private record ImportOwner(Long salesUserId, String salesUserName, Long deptId, String deptName) {
    }

    private void checkRowLimit(int size) {
        if (size == 0) {
            throw new BusinessException("导入文件为空，请检查模板与数据");
        }
        if (size > MAX_ROWS) {
            throw new BusinessException("单次导入最多 " + MAX_ROWS + " 行，当前 " + size + " 行，请拆分文件");
        }
    }

    private void addError(RowContext ctx, String column, String type, String message) {
        DataImportError error = new DataImportError();
        error.setTaskId((Long) ctx.data.get("taskId"));
        error.setRowNum(ctx.rowNum);
        error.setColumnName(column);
        error.setErrorType(type);
        error.setErrorMessage(MaskUtil.maskSensitive(message));
        error.setRawData(MaskUtil.maskSensitive((String) ctx.data.get("rawJson")));
        ctx.errors.add(error);
    }

    private String requireText(RowContext ctx, String column, String value) {
        if (value == null || value.trim().isEmpty()) {
            addError(ctx, column, "REQUIRED", column + "不能为空");
            return null;
        }
        String text = value.trim();
        char first = text.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@'
                || first == '\t' || first == '\r') {
            addError(ctx, column, "FORMAT", column + "不能以公式控制字符开头");
            return null;
        }
        return text;
    }

    private String requirePhone(RowContext ctx, String value) {
        String phone = requireText(ctx, "手机号", value);
        if (phone != null && !PHONE_PATTERN.matcher(phone).matches()) {
            addError(ctx, "手机号", "FORMAT", "手机号格式错误: " + phone);
            return null;
        }
        return phone;
    }

    private Long requireChannel(RowContext ctx, String channelName) {
        String name = requireText(ctx, "渠道名称", channelName);
        if (name == null) {
            return null;
        }
        Long id = names.channelIdByName(name);
        if (id == null) {
            addError(ctx, "渠道名称", "REF_MISSING", "渠道不存在: " + name);
        }
        return id;
    }

    private Long optionalProduct(RowContext ctx, String productName) {
        String name = trimOrNull(productName);
        if (name == null) {
            return null;
        }
        Long id = names.productIdByName(name);
        if (id == null) {
            addError(ctx, "课程产品", "REF_MISSING", "课程产品不存在: " + name);
        }
        return id;
    }

    private BigDecimal requireAmount(RowContext ctx, String column, String value) {
        String text = requireText(ctx, column, value);
        if (text == null) {
            return null;
        }
        return parseAmount(ctx, column, text);
    }

    private BigDecimal optionalAmount(RowContext ctx, String column, String value) {
        String text = trimOrNull(value);
        return text == null ? BigDecimal.ZERO : parseAmount(ctx, column, text);
    }

    private BigDecimal parseAmount(RowContext ctx, String column, String text) {
        try {
            BigDecimal amount = new BigDecimal(text);
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                addError(ctx, column, "RANGE", column + "不能小于 0");
                return null;
            }
            return amount.setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            addError(ctx, column, "FORMAT", column + "不是合法金额: " + text);
            return null;
        }
    }

    private LocalDateTime requireDateTime(RowContext ctx, String column, String value) {
        String text = requireText(ctx, column, value);
        if (text == null) {
            return null;
        }
        return parseDateTime(ctx, column, text);
    }

    private LocalDateTime optionalDateTime(RowContext ctx, String column, String value) {
        String text = trimOrNull(value);
        return text == null ? null : parseDateTime(ctx, column, text);
    }

    private LocalDateTime parseDateTime(RowContext ctx, String column, String text) {
        try {
            return LocalDateTime.parse(text, DT);
        } catch (Exception e) {
            addError(ctx, column, "FORMAT", column + "格式应为 yyyy-MM-dd HH:mm:ss: " + text);
            return null;
        }
    }

    private LocalDate requireDate(RowContext ctx, String column, String value) {
        String text = requireText(ctx, column, value);
        if (text == null) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (Exception e) {
            addError(ctx, column, "FORMAT", column + "格式应为 yyyy-MM-dd: " + text);
            return null;
        }
    }

    private String trimOrNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private Integer parseIntOrNull(String value) {
        try {
            return value == null || value.trim().isEmpty() ? null : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private long parseLongOrZero(String value) {
        try {
            return value == null || value.trim().isEmpty() ? 0 : Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** 由订单状态推导支付状态 */
    private int derivePayStatus(Integer orderStatus) {
        if (orderStatus == null) {
            return 0;
        }
        return switch (orderStatus) {
            case 2 -> 1;
            case 4 -> 3;
            case 5 -> 2;
            default -> 0;
        };
    }
}

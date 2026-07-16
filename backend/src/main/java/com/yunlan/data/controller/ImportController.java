package com.yunlan.data.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunlan.common.excel.ExcelExportUtil;
import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.common.util.MaskUtil;
import com.yunlan.data.entity.DataImportError;
import com.yunlan.data.entity.DataImportTask;
import com.yunlan.data.mapper.ImportCrudMapper;
import com.yunlan.data.mapper.ImportErrorMapper;
import com.yunlan.data.service.ImportService;
import com.yunlan.data.vo.ChannelCostImportRow;
import com.yunlan.data.vo.LeadImportRow;
import com.yunlan.data.vo.OrderImportRow;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 数据导入：模板下载 / 上传 / 任务列表 / 错误明细 / 错误文件下载
 */
@RestController
@RequestMapping("/api/data/import")
public class ImportController {

    private static final long MAX_UPLOAD_BYTES = 10L * 1024 * 1024;

    private static final Map<String, Class<?>> TEMPLATE_CLASSES = Map.of(
            "LEAD", LeadImportRow.class,
            "ORDER", OrderImportRow.class,
            "CHANNEL_COST", ChannelCostImportRow.class);
    private static final Map<String, String> TEMPLATE_NAMES = Map.of(
            "LEAD", "线索导入模板",
            "ORDER", "订单导入模板",
            "CHANNEL_COST", "渠道成本导入模板");

    private final ImportService importService;
    private final ImportCrudMapper taskMapper;
    private final ImportErrorMapper errorMapper;

    public ImportController(ImportService importService, ImportCrudMapper taskMapper,
                            ImportErrorMapper errorMapper) {
        this.importService = importService;
        this.taskMapper = taskMapper;
        this.errorMapper = errorMapper;
    }

    @PreAuthorize("@permission.hasPermission('data:import:view')")
    @GetMapping("/types")
    public Result<List<Map<String, String>>> types() {
        return Result.ok(TEMPLATE_NAMES.entrySet().stream()
                .map(e -> Map.of("type", e.getKey(), "name", e.getValue()))
                .toList());
    }

    @PreAuthorize("@permission.hasPermission('data:import:view')")
    @OperationLog(module = "数据中心", type = "DOWNLOAD", name = "下载导入模板")
    @GetMapping("/template")
    public void template(@RequestParam String type, HttpServletResponse response) throws IOException {
        Class<?> clazz = TEMPLATE_CLASSES.get(type);
        if (clazz == null) {
            throw new BusinessException("暂不支持的导入类型: " + type);
        }
        ExcelExportUtil.prepareResponse(response, TEMPLATE_NAMES.get(type));
        EasyExcel.write(response.getOutputStream(), clazz).sheet("模板").doWrite(List.of());
    }

    @PreAuthorize("@permission.hasPermission('data:import:upload')")
    @OperationLog(module = "数据中心", type = "IMPORT", name = "Excel 数据导入")
    @PostMapping("/upload")
    public Result<DataImportTask> upload(@RequestParam String type,
                                         @RequestParam(required = false) Long ownerSalesUserId,
                                         @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件为空");
        }
        validateWorkbook(file);
        return Result.ok(importService.importFile(type, file, SecurityUtil.getLoginUser(), ownerSalesUserId));
    }

    void validateWorkbook(MultipartFile file) throws IOException {
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase(java.util.Locale.ROOT).endsWith(".xlsx")) {
            throw new BusinessException("仅支持 .xlsx 格式文件");
        }
        if (file.getSize() > MAX_UPLOAD_BYTES) {
            throw new BusinessException("上传文件不能超过 10MB");
        }
        try (InputStream input = file.getInputStream()) {
            if (input.read() != 'P' || input.read() != 'K') {
                throw new BusinessException("文件内容不是有效的 XLSX 工作簿");
            }
        }
    }

    @PreAuthorize("@permission.hasPermission('data:import:view')")
    @GetMapping("/tasks")
    public Result<List<DataImportTask>> tasks() {
        var user = SecurityUtil.getLoginUser();
        List<DataImportTask> tasks = taskMapper.selectList(new LambdaQueryWrapper<DataImportTask>()
                .eq(user.getDataScope() == null || user.getDataScope() != 1,
                        DataImportTask::getOperatorId, user.getUserId())
                .orderByDesc(DataImportTask::getId)
                .last("LIMIT 100"));
        tasks.forEach(task -> task.setErrorMessage(MaskUtil.maskSensitive(task.getErrorMessage())));
        return Result.ok(tasks);
    }

    @PreAuthorize("@permission.hasPermission('data:import:view')")
    @GetMapping("/tasks/{id}/errors")
    public Result<List<DataImportError>> errors(@PathVariable Long id) {
        requireTaskAccess(id);
        List<DataImportError> errors = errorMapper.selectList(new LambdaQueryWrapper<DataImportError>()
                .eq(DataImportError::getTaskId, id)
                .select(DataImportError::getId, DataImportError::getTaskId, DataImportError::getRowNum,
                        DataImportError::getColumnName, DataImportError::getErrorType,
                        DataImportError::getErrorMessage)
                .orderByAsc(DataImportError::getRowNum)
                .last("LIMIT 500"));
        errors.forEach(error -> error.setErrorMessage(MaskUtil.maskSensitive(error.getErrorMessage())));
        return Result.ok(errors);
    }

    @PreAuthorize("@permission.hasPermission('data:import:error-download')")
    @OperationLog(module = "数据中心", type = "DOWNLOAD", name = "下载导入错误文件")
    @GetMapping("/tasks/{id}/error-file")
    public void errorFile(@PathVariable Long id, HttpServletResponse response) throws IOException {
        requireTaskAccess(id);
        List<DataImportError> errors = errorMapper.selectList(new LambdaQueryWrapper<DataImportError>()
                .eq(DataImportError::getTaskId, id)
                .orderByAsc(DataImportError::getRowNum));
        List<List<Object>> rows = new ArrayList<>();
        for (DataImportError error : errors) {
            rows.add(List.of(error.getRowNum(), error.getColumnName(), error.getErrorType(),
                    MaskUtil.maskSensitive(error.getErrorMessage())));
        }
        ExcelExportUtil.writeDynamic(response, "导入错误明细",
                List.of("行号", "出错列", "错误类型", "错误原因"), rows);
    }

    private void requireTaskAccess(Long taskId) {
        DataImportTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("导入任务不存在");
        }
        var user = SecurityUtil.getLoginUser();
        boolean allData = user.getDataScope() != null && user.getDataScope() == 1;
        if (!allData && !user.getUserId().equals(task.getOperatorId())) {
            throw new org.springframework.security.access.AccessDeniedException("无权访问该导入任务");
        }
    }
}

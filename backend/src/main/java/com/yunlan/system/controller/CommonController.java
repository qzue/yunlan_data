package com.yunlan.system.controller;

import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.datapermission.DataPermissionService;
import com.yunlan.common.result.Result;
import com.yunlan.system.mapper.CommonMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 筛选器下拉数据源：部门/销售受数据权限裁剪
 */
@RestController
@RequestMapping("/api/common")
public class CommonController {

    private final CommonMapper commonMapper;
    private final DataPermissionService dataPermissionService;

    public CommonController(CommonMapper commonMapper, DataPermissionService dataPermissionService) {
        this.commonMapper = commonMapper;
        this.dataPermissionService = dataPermissionService;
    }

    @GetMapping("/options/channels")
    public Result<List<Map<String, Object>>> channels() {
        return Result.ok(commonMapper.selectChannelOptions());
    }

    @GetMapping("/options/products")
    public Result<List<Map<String, Object>>> products() {
        return Result.ok(commonMapper.selectProductOptions());
    }

    @GetMapping("/options/depts")
    public Result<List<Map<String, Object>>> depts() {
        DataPermissionCondition p = dataPermissionService.build(null, null);
        return Result.ok(commonMapper.selectDeptOptions(p.getAllData() ? null : p.getDeptIds()));
    }

    @GetMapping("/options/sales-users")
    public Result<List<Map<String, Object>>> salesUsers() {
        DataPermissionCondition p = dataPermissionService.build(null, null);
        // 仅本人范围只返回自己；部门范围按部门集合裁剪
        Long onlyUserId = p.getDataScope() != null && p.getDataScope() == 4 ? p.getUserId() : null;
        return Result.ok(commonMapper.selectSalesUserOptions(
                p.getAllData() ? null : p.getDeptIds(), onlyUserId));
    }

    @GetMapping("/options/regions")
    public Result<List<Map<String, Object>>> regions() {
        return Result.ok(commonMapper.selectProvinceOptions());
    }

    @GetMapping("/dict/{dictType}")
    public Result<List<Map<String, Object>>> dict(@PathVariable String dictType) {
        return Result.ok(commonMapper.selectDictData(dictType));
    }
}

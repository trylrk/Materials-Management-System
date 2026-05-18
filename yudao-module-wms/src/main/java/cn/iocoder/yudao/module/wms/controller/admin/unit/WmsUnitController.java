package cn.iocoder.yudao.module.wms.controller.admin.unit;

import cn.hutool.core.convert.Convert;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import cn.iocoder.yudao.module.wms.service.unit.WmsUnitService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - WMS 单位")
@RestController
@RequestMapping("/wms/unit")
@Validated
public class WmsUnitController {

    @Resource
    private WmsUnitService unitService;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建单位")
    @PreAuthorize("@ss.hasPermission('wms:unit:create')")
    public CommonResult<Long> createUnit(@Valid @RequestBody WmsUnitSaveReqVO createReqVO) {
        return success(unitService.createUnit(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新单位")
    @PreAuthorize("@ss.hasPermission('wms:unit:update')")
    public CommonResult<Boolean> updateUnit(@Valid @RequestBody WmsUnitSaveReqVO updateReqVO) {
        unitService.updateUnit(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除单位")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:unit:delete')")
    public CommonResult<Boolean> deleteUnit(@RequestParam("id") Long id) {
        unitService.deleteUnit(id);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "修改单位状态")
    @PreAuthorize("@ss.hasPermission('wms:unit:update')")
    public CommonResult<Boolean> updateUnitStatus(@RequestParam("id") Long id,
                                                  @RequestParam("status") Integer status) {
        unitService.updateUnitStatus(id, status);
        return success(true);
    }

    @PutMapping("/batch-update-status")
    @Operation(summary = "批量修改单位状态")
    @PreAuthorize("@ss.hasPermission('wms:unit:update')")
    public CommonResult<Boolean> updateUnitStatusBatch(@RequestBody List<Long> ids,
                                                       @RequestParam("status") Integer status) {
        ids.forEach(id -> unitService.updateUnitStatus(id, status));
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除单位")
    @PreAuthorize("@ss.hasPermission('wms:unit:delete')")
    public CommonResult<Boolean> deleteUnitBatch(@RequestBody List<Long> ids) {
        ids.forEach(unitService::deleteUnit);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得单位")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:unit:query')")
    public CommonResult<WmsUnitRespVO> getUnit(@RequestParam("id") Long id) {
        WmsUnitDO unit = unitService.getUnit(id);
        WmsUnitRespVO respVO = BeanUtils.toBean(unit, WmsUnitRespVO.class);
        if (respVO != null) {
            fillUserNicknames(List.of(respVO));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得单位分页")
    @PreAuthorize("@ss.hasPermission('wms:unit:query')")
    public CommonResult<PageResult<WmsUnitRespVO>> getUnitPage(@Valid WmsUnitPageReqVO pageReqVO) {
        PageResult<WmsUnitDO> pageResult = unitService.getUnitPage(pageReqVO);
        PageResult<WmsUnitRespVO> respPageResult = BeanUtils.toBean(pageResult, WmsUnitRespVO.class);
        fillUserNicknames(respPageResult.getList());
        return success(respPageResult);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得单位精简列表")
    public CommonResult<List<WmsUnitRespVO>> getUnitSimpleList() {
        return success(unitService.getUnitSimpleList());
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出单位 Excel")
    @PreAuthorize("@ss.hasPermission('wms:unit:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportUnitExcel(@Valid WmsUnitPageReqVO pageReqVO, HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WmsUnitDO> list = unitService.getUnitPage(pageReqVO).getList();
        List<WmsUnitRespVO> respList = BeanUtils.toBean(list, WmsUnitRespVO.class);
        fillUserNicknames(respList);
        ExcelUtils.write(response, "单位管理.xls", "数据", WmsUnitRespVO.class,
                respList);
        response.flushBuffer();
    }

    private void fillUserNicknames(List<WmsUnitRespVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<WmsUnitRespVO> filteredList = CollectionUtils.filterList(list, item -> item != null);
        if (filteredList.isEmpty()) {
            return;
        }
        Set<Long> userIds = CollectionUtils.convertSet(filteredList, item -> Convert.toLong(item.getCreator(), null))
                .stream().filter(v -> v != null && v > 0).collect(java.util.stream.Collectors.toSet());
        userIds.addAll(CollectionUtils.convertSet(filteredList, item -> Convert.toLong(item.getUpdater(), null))
                .stream().filter(v -> v != null && v > 0).collect(java.util.stream.Collectors.toSet()));
        if (userIds.isEmpty()) {
            filteredList.forEach(item -> {
                item.setCreatorName(item.getCreator());
                item.setUpdaterName(item.getUpdater());
            });
            return;
        }
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        filteredList.forEach(item -> {
            Long creatorId = Convert.toLong(item.getCreator(), null);
            if (creatorId != null) {
                AdminUserRespDTO user = userMap.get(creatorId);
                item.setCreatorName(user != null ? user.getNickname() : item.getCreator());
            } else {
                item.setCreatorName(item.getCreator());
            }
            Long updaterId = Convert.toLong(item.getUpdater(), null);
            if (updaterId != null) {
                AdminUserRespDTO user = userMap.get(updaterId);
                item.setUpdaterName(user != null ? user.getNickname() : item.getUpdater());
            } else {
                item.setUpdaterName(item.getUpdater());
            }
        });
    }

}

package cn.iocoder.yudao.module.wms.controller.admin.materialout;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.wms.controller.admin.materialout.vo.*;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialout.WmsMaterialOutDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialout.WmsMaterialOutItemDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.project.WmsProjectMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import cn.iocoder.yudao.module.wms.service.materialout.WmsMaterialOutService;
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
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 材料出库")
@RestController
@RequestMapping("/wms/material-out")
@Validated
public class WmsMaterialOutController {

    @Resource
    private WmsMaterialOutService materialOutService;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private WmsMaterialMapper materialMapper;
    @Resource
    private WmsProjectMapper projectMapper;
    @Resource
    private WmsUnitMapper unitMapper;

    @PostMapping("/create")
    @Operation(summary = "创建材料出库")
    @PreAuthorize("@ss.hasPermission('wms:materialOut:create')")
    public CommonResult<Long> createMaterialOut(@Valid @RequestBody MaterialOutSaveReqVO createReqVO) {
        return success(materialOutService.createMaterialOut(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新材料出库")
    @PreAuthorize("@ss.hasPermission('wms:materialOut:update')")
    public CommonResult<Boolean> updateMaterialOut(@Valid @RequestBody MaterialOutSaveReqVO updateReqVO) {
        materialOutService.updateMaterialOut(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除材料出库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialOut:delete')")
    public CommonResult<Boolean> deleteMaterialOut(@RequestParam("id") Long id) {
        materialOutService.deleteMaterialOut(id);
        return success(true);
    }

    @PutMapping("/confirm")
    @Operation(summary = "确认材料出库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialOut:confirm')")
    public CommonResult<Boolean> confirmMaterialOut(@RequestParam("id") Long id) {
        materialOutService.confirmMaterialOut(id);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "作废材料出库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialOut:cancel')")
    public CommonResult<Boolean> cancelMaterialOut(@RequestParam("id") Long id) {
        materialOutService.cancelMaterialOut(id);
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除材料出库")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialOut:delete')")
    public CommonResult<Boolean> batchDeleteMaterialOut(@RequestParam("ids") List<Long> ids) {
        materialOutService.batchDeleteMaterialOut(ids);
        return success(true);
    }

    @PutMapping("/batch-confirm")
    @Operation(summary = "批量确认材料出库")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialOut:confirm')")
    public CommonResult<Boolean> batchConfirmMaterialOut(@RequestParam("ids") List<Long> ids) {
        materialOutService.batchConfirmMaterialOut(ids);
        return success(true);
    }

    @PutMapping("/batch-cancel")
    @Operation(summary = "批量作废材料出库")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialOut:cancel')")
    public CommonResult<Boolean> batchCancelMaterialOut(@RequestParam("ids") List<Long> ids) {
        materialOutService.batchCancelMaterialOut(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得材料出库单详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialOut:query')")
    public CommonResult<MaterialOutRespVO> getMaterialOut(@RequestParam("id") Long id) {
        WmsMaterialOutDO materialOut = materialOutService.getMaterialOut(id);
        if (materialOut == null) {
            return success(null);
        }

        MaterialOutRespVO respVO = BeanUtils.toBean(materialOut, MaterialOutRespVO.class);
        fillItems(respVO);
        fillProjectNames(Collections.singletonList(respVO));
        fillCreatorAndUpdaterNames(Collections.singletonList(respVO));
        return success(respVO);
    }

    private void fillItems(MaterialOutRespVO respVO) {
        List<WmsMaterialOutItemDO> itemList = materialOutService.getMaterialOutItemList(respVO.getId());
        if (CollUtil.isNotEmpty(itemList)) {
            List<MaterialOutItemRespVO> itemRespVOList = itemList.stream().map(item -> {
                MaterialOutItemRespVO itemRespVO = BeanUtils.toBean(item, MaterialOutItemRespVO.class);
                WmsMaterialDO material = materialMapper.selectById(item.getMaterialId());
                if (material != null) {
                    itemRespVO.setMaterialName(material.getName());
                    itemRespVO.setMaterialSpec1(material.getSpec1());
                    itemRespVO.setMaterialSpec2(material.getSpec2());
                    itemRespVO.setMaterialSpec3(material.getSpec3());
                    if (material.getUnitId() != null) {
                        itemRespVO.setMaterialUnitName(unitMapper.selectById(material.getUnitId()).getName());
                    }
                }
                return itemRespVO;
            }).collect(Collectors.toList());
            respVO.setItems(itemRespVOList);
        }
    }

    @GetMapping("/page")
    @Operation(summary = "获得材料出库分页")
    @PreAuthorize("@ss.hasPermission('wms:materialOut:query')")
    public CommonResult<PageResult<MaterialOutRespVO>> getMaterialOutPage(@Valid MaterialOutPageReqVO pageReqVO) {
        PageResult<WmsMaterialOutDO> pageResult = materialOutService.getMaterialOutPage(pageReqVO);
        List<MaterialOutRespVO> list = pageResult.getList().stream()
                .map(out -> {
                    MaterialOutRespVO respVO = BeanUtils.toBean(out, MaterialOutRespVO.class);
                    fillItems(respVO);
                    return respVO;
                })
                .collect(Collectors.toList());

        fillProjectNames(list);
        fillCreatorAndUpdaterNames(list);
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/export")
    @Operation(summary = "导出材料出库 Excel")
    @PreAuthorize("@ss.hasPermission('wms:materialOut:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportMaterialOutExcel(@Valid MaterialOutPageReqVO pageReqVO,
                                       HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(Integer.MAX_VALUE);
        PageResult<WmsMaterialOutDO> pageResult = materialOutService.getMaterialOutPage(pageReqVO);
        List<MaterialOutRespVO> list = pageResult.getList().stream()
                .map(out -> BeanUtils.toBean(out, MaterialOutRespVO.class))
                .collect(Collectors.toList());
        fillProjectNames(list);
        fillCreatorAndUpdaterNames(list);
        list.forEach(vo -> {
            if (vo.getOutDate() != null) {
                vo.setOutDateStr(LocalDateTimeUtil.format(vo.getOutDate(), "yyyy-MM-dd"));
            }
            if (vo.getCreateTime() != null) {
                vo.setCreateTimeStr(LocalDateTimeUtil.format(vo.getCreateTime(), DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND));
            }
        });
        ExcelUtils.write(response, "材料出库单.xls", "材料出库", MaterialOutRespVO.class, list);
        response.flushBuffer();
    }

    private void fillCreatorAndUpdaterNames(List<MaterialOutRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }

        Set<Long> userIds = new HashSet<>();
        list.forEach(vo -> {
            if (vo.getCreator() != null && !vo.getCreator().isEmpty()) {
                userIds.add(Long.parseLong(vo.getCreator()));
            }
            if (vo.getUpdater() != null && !vo.getUpdater().isEmpty()) {
                userIds.add(Long.parseLong(vo.getUpdater()));
            }
        });

        if (CollUtil.isNotEmpty(userIds)) {
            Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
            for (MaterialOutRespVO vo : list) {
                if (vo.getCreator() != null && !vo.getCreator().isEmpty()) {
                    AdminUserRespDTO user = userMap.get(Long.parseLong(vo.getCreator()));
                    vo.setCreatorName(user != null ? user.getNickname() : null);
                }
                if (vo.getUpdater() != null && !vo.getUpdater().isEmpty()) {
                    AdminUserRespDTO user = userMap.get(Long.parseLong(vo.getUpdater()));
                    vo.setUpdaterName(user != null ? user.getNickname() : null);
                }
            }
        }
    }

    private void fillProjectNames(List<MaterialOutRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Set<Long> projectIds = list.stream().map(MaterialOutRespVO::getProjectId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        if (CollUtil.isEmpty(projectIds)) {
            return;
        }
        Map<Long, WmsProjectDO> projectMap = CollectionUtils.convertMap(projectMapper.selectBatchIds(projectIds), WmsProjectDO::getId);
        list.forEach(vo -> {
            if (vo.getProjectId() != null) {
                WmsProjectDO project = projectMap.get(vo.getProjectId());
                vo.setProjectName(project != null ? project.getName() : null);
            }
        });
    }



}

package cn.iocoder.yudao.module.wms.controller.admin.materialin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.wms.controller.admin.materialin.vo.*;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialin.WmsMaterialInDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialin.WmsMaterialInItemDO;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import cn.iocoder.yudao.module.wms.service.materialin.WmsMaterialInService;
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
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 材料入库")
@RestController
@RequestMapping("/wms/material-in")
@Validated
public class WmsMaterialInController {

    @Resource
    private WmsMaterialInService materialInService;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private WmsMaterialMapper materialMapper;
    @Resource
    private WmsUnitMapper unitMapper;

    @PostMapping("/create")
    @Operation(summary = "创建材料入库")
    @PreAuthorize("@ss.hasPermission('wms:materialIn:create')")
    public CommonResult<Long> createMaterialIn(@Valid @RequestBody MaterialInSaveReqVO createReqVO) {
        return success(materialInService.createMaterialIn(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新材料入库")
    @PreAuthorize("@ss.hasPermission('wms:materialIn:update')")
    public CommonResult<Boolean> updateMaterialIn(@Valid @RequestBody MaterialInSaveReqVO updateReqVO) {
        materialInService.updateMaterialIn(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除材料入库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialIn:delete')")
    public CommonResult<Boolean> deleteMaterialIn(@RequestParam("id") Long id) {
        materialInService.deleteMaterialIn(id);
        return success(true);
    }

    @PutMapping("/confirm")
    @Operation(summary = "确认材料入库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialIn:confirm')")
    public CommonResult<Boolean> confirmMaterialIn(@RequestParam("id") Long id) {
        materialInService.confirmMaterialIn(id);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "作废材料入库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialIn:cancel')")
    public CommonResult<Boolean> cancelMaterialIn(@RequestParam("id") Long id) {
        materialInService.cancelMaterialIn(id);
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除材料入库")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialIn:delete')")
    public CommonResult<Boolean> batchDeleteMaterialIn(@RequestParam("ids") List<Long> ids) {
        materialInService.batchDeleteMaterialIn(ids);
        return success(true);
    }

    @PutMapping("/batch-confirm")
    @Operation(summary = "批量确认材料入库")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialIn:confirm')")
    public CommonResult<Boolean> batchConfirmMaterialIn(@RequestParam("ids") List<Long> ids) {
        materialInService.batchConfirmMaterialIn(ids);
        return success(true);
    }

    @PutMapping("/batch-cancel")
    @Operation(summary = "批量作废材料入库")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialIn:cancel')")
    public CommonResult<Boolean> batchCancelMaterialIn(@RequestParam("ids") List<Long> ids) {
        materialInService.batchCancelMaterialIn(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得材料入库单详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialIn:query')")
    public CommonResult<MaterialInRespVO> getMaterialIn(@RequestParam("id") Long id) {
        WmsMaterialInDO materialIn = materialInService.getMaterialIn(id);
        if (materialIn == null) {
            return success(null);
        }

        MaterialInRespVO respVO = BeanUtils.toBean(materialIn, MaterialInRespVO.class);
        fillItems(respVO);
        fillCreatorAndUpdaterNames(java.util.Collections.singletonList(respVO));
        return success(respVO);
    }

    private void fillItems(MaterialInRespVO respVO) {
        List<WmsMaterialInItemDO> itemList = materialInService.getMaterialInItemList(respVO.getId());
        if (CollUtil.isNotEmpty(itemList)) {
            List<MaterialInItemRespVO> itemRespVOList = itemList.stream().map(item -> {
                MaterialInItemRespVO itemRespVO = BeanUtils.toBean(item, MaterialInItemRespVO.class);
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
    @Operation(summary = "获得材料入库分页")
    @PreAuthorize("@ss.hasPermission('wms:materialIn:query')")
    public CommonResult<PageResult<MaterialInRespVO>> getMaterialInPage(@Valid MaterialInPageReqVO pageReqVO) {
        PageResult<WmsMaterialInDO> pageResult = materialInService.getMaterialInPage(pageReqVO);
        List<MaterialInRespVO> list = pageResult.getList().stream()
                .map(in -> {
                    MaterialInRespVO respVO = BeanUtils.toBean(in, MaterialInRespVO.class);
                    fillItems(respVO);
                    return respVO;
                })
                .collect(Collectors.toList());
        
        fillCreatorAndUpdaterNames(list);
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/export")
    @Operation(summary = "导出材料入库 Excel")
    @PreAuthorize("@ss.hasPermission('wms:materialIn:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportMaterialInExcel(@Valid MaterialInPageReqVO pageReqVO,
                                      HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(Integer.MAX_VALUE);
        PageResult<WmsMaterialInDO> pageResult = materialInService.getMaterialInPage(pageReqVO);
        List<MaterialInRespVO> list = pageResult.getList().stream()
                .map(in -> BeanUtils.toBean(in, MaterialInRespVO.class))
                .collect(Collectors.toList());
        fillCreatorAndUpdaterNames(list);
        list.forEach(vo -> {
            if (vo.getInDate() != null) {
                vo.setInDateStr(LocalDateTimeUtil.format(vo.getInDate(), "yyyy-MM-dd"));
            }
            if (vo.getCreateTime() != null) {
                vo.setCreateTimeStr(LocalDateTimeUtil.format(vo.getCreateTime(), DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND));
            }
        });
        ExcelUtils.write(response, "材料入库单.xls", "材料入库", MaterialInRespVO.class, list);
        response.flushBuffer();
    }

    private void fillCreatorAndUpdaterNames(List<MaterialInRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }

        Set<Long> userIds = new java.util.HashSet<>();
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
            for (MaterialInRespVO vo : list) {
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

}

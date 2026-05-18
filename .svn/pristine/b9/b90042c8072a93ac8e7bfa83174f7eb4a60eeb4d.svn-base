package cn.iocoder.yudao.module.wms.controller.admin.materialcheck;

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
import cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo.*;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck.WmsMaterialCheckDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck.WmsMaterialCheckItemDO;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import cn.iocoder.yudao.module.wms.service.materialcheck.WmsMaterialCheckService;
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

@Tag(name = "管理后台 - 材料盘点")
@RestController
@RequestMapping("/wms/material-check")
@Validated
public class WmsMaterialCheckController {

    @Resource
    private WmsMaterialCheckService materialCheckService;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private WmsMaterialMapper materialMapper;
    @Resource
    private WmsUnitMapper unitMapper;

    @PostMapping("/create")
    @Operation(summary = "创建材料盘点")
    @PreAuthorize("@ss.hasPermission('wms:materialCheck:create')")
    public CommonResult<Long> createMaterialCheck(@Valid @RequestBody WmsMaterialCheckSaveReqVO createReqVO) {
        return success(materialCheckService.createMaterialCheck(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新材料盘点")
    @PreAuthorize("@ss.hasPermission('wms:materialCheck:update')")
    public CommonResult<Boolean> updateMaterialCheck(@Valid @RequestBody WmsMaterialCheckSaveReqVO updateReqVO) {
        materialCheckService.updateMaterialCheck(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除材料盘点")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialCheck:delete')")
    public CommonResult<Boolean> deleteMaterialCheck(@RequestParam("id") Long id) {
        materialCheckService.deleteMaterialCheck(id);
        return success(true);
    }

    @PutMapping("/confirm")
    @Operation(summary = "确认材料盘点")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialCheck:confirm')")
    public CommonResult<Boolean> confirmMaterialCheck(@RequestParam("id") Long id) {
        materialCheckService.confirmMaterialCheck(id);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "作废材料盘点")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialCheck:cancel')")
    public CommonResult<Boolean> cancelMaterialCheck(@RequestParam("id") Long id) {
        materialCheckService.cancelMaterialCheck(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得材料盘点单详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:materialCheck:query')")
    public CommonResult<WmsMaterialCheckRespVO> getMaterialCheck(@RequestParam("id") Long id) {
        WmsMaterialCheckDO materialCheck = materialCheckService.getMaterialCheck(id);
        if (materialCheck == null) {
            return success(null);
        }

        WmsMaterialCheckRespVO respVO = BeanUtils.toBean(materialCheck, WmsMaterialCheckRespVO.class);
        List<WmsMaterialCheckItemDO> itemList = materialCheckService.getMaterialCheckItemList(id);
        if (CollUtil.isNotEmpty(itemList)) {
            List<WmsMaterialCheckItemRespVO> itemRespVOList = itemList.stream().map(item -> {
                WmsMaterialCheckItemRespVO itemRespVO = BeanUtils.toBean(item, WmsMaterialCheckItemRespVO.class);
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
        fillCreatorAndUpdaterNames(java.util.Collections.singletonList(respVO));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得材料盘点分页")
    @PreAuthorize("@ss.hasPermission('wms:materialCheck:query')")
    public CommonResult<PageResult<WmsMaterialCheckRespVO>> getMaterialCheckPage(@Valid WmsMaterialCheckPageReqVO pageReqVO) {
        PageResult<WmsMaterialCheckDO> pageResult = materialCheckService.getMaterialCheckPage(pageReqVO);
        List<WmsMaterialCheckRespVO> list = pageResult.getList().stream()
                .map(check -> BeanUtils.toBean(check, WmsMaterialCheckRespVO.class))
                .collect(Collectors.toList());
        
        fillCreatorAndUpdaterNames(list);
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/export")
    @Operation(summary = "导出材料盘点 Excel")
    @PreAuthorize("@ss.hasPermission('wms:materialCheck:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportMaterialCheckExcel(@Valid WmsMaterialCheckPageReqVO pageReqVO,
                                         HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(Integer.MAX_VALUE);
        PageResult<WmsMaterialCheckDO> pageResult = materialCheckService.getMaterialCheckPage(pageReqVO);
        List<WmsMaterialCheckRespVO> list = pageResult.getList().stream()
                .map(check -> BeanUtils.toBean(check, WmsMaterialCheckRespVO.class))
                .collect(Collectors.toList());
        fillCreatorAndUpdaterNames(list);
        list.forEach(vo -> {
            if (vo.getCheckDate() != null) {
                vo.setCheckDateStr(LocalDateTimeUtil.format(vo.getCheckDate(), "yyyy-MM-dd"));
            }
            if (vo.getCreateTime() != null) {
                vo.setCreateTimeStr(LocalDateTimeUtil.format(vo.getCreateTime(), DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND));
            }
        });
        ExcelUtils.write(response, "材料盘点单.xls", "材料盘点", WmsMaterialCheckRespVO.class, list);
        response.flushBuffer();
    }

    private void fillCreatorAndUpdaterNames(List<WmsMaterialCheckRespVO> list) {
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
            for (WmsMaterialCheckRespVO vo : list) {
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

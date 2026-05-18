package cn.iocoder.yudao.module.wms.controller.admin.material;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.WmsMaterialPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.WmsMaterialImportExcelVO;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.WmsMaterialImportReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.WmsMaterialImportRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.WmsMaterialRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.WmsMaterialSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.WmsMaterialSimpleRespVO;
import cn.iocoder.yudao.module.wms.service.material.WmsMaterialService;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - WMS 材料")
@RestController
@RequestMapping("/wms/material")
@Validated
public class WmsMaterialController {

    @Resource
    private WmsMaterialService materialService;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建材料")
    @PreAuthorize("@ss.hasPermission('wms:material:create')")
    public CommonResult<Long> createMaterial(@Valid @RequestBody WmsMaterialSaveReqVO createReqVO) {
        return success(materialService.createMaterial(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新材料")
    @PreAuthorize("@ss.hasPermission('wms:material:update')")
    public CommonResult<Boolean> updateMaterial(@Valid @RequestBody WmsMaterialSaveReqVO updateReqVO) {
        materialService.updateMaterial(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除材料")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:material:delete')")
    public CommonResult<Boolean> deleteMaterial(@RequestParam("id") Long id) {
        materialService.deleteMaterial(id);
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除材料")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('wms:material:delete')")
    public CommonResult<Boolean> batchDeleteMaterial(@RequestParam("ids") List<Long> ids) {
        materialService.batchDeleteMaterial(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得材料")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:material:query')")
    public CommonResult<WmsMaterialRespVO> getMaterial(@RequestParam("id") Long id) {
        return success(materialService.getMaterial(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得材料分页")
    @PreAuthorize("@ss.hasPermission('wms:material:query')")
    public CommonResult<PageResult<WmsMaterialRespVO>> getMaterialPage(@Valid WmsMaterialPageReqVO pageReqVO) {
        PageResult<WmsMaterialRespVO> pageResult = materialService.getMaterialPage(pageReqVO);
        fillCreatorAndUpdaterNames(pageResult.getList());
        return success(pageResult);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得材料精简列表")
    public CommonResult<List<WmsMaterialSimpleRespVO>> getMaterialSimpleList() {
        return success(materialService.getMaterialSimpleList());
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "下载材料导入模板")
    @PreAuthorize("@ss.hasPermission('wms:material:create')")
    public void importTemplate(HttpServletResponse response) throws IOException {
        List<WmsMaterialImportExcelVO> list = Arrays.asList(
                WmsMaterialImportExcelVO.builder().name("螺纹钢").materialType("主材")
                        .spec1("HRB400").spec2("12mm").spec3("9m").unitName("吨")
                        .stockQty(java.math.BigDecimal.ZERO).remark("示例数据").build(),
                WmsMaterialImportExcelVO.builder().name("安全帽").materialType("辅材")
                        .spec1("黄色").spec2("").spec3("").unitName("个")
                        .stockQty(java.math.BigDecimal.TEN).remark("支持填写中文类型").build()
        );
        ExcelUtils.write(response, "材料导入模板.xls", "材料数据", WmsMaterialImportExcelVO.class, list);
    }

    @PostMapping("/import")
    @Operation(summary = "导入材料 Excel")
    @PreAuthorize("@ss.hasPermission('wms:material:create')")
    public CommonResult<WmsMaterialImportRespVO> importMaterialExcel(@Valid WmsMaterialImportReqVO importReqVO)
            throws Exception {
        List<WmsMaterialImportExcelVO> list = ExcelUtils.read(importReqVO.getFile(), WmsMaterialImportExcelVO.class);
        return success(materialService.importMaterialList(list, importReqVO.getUpdateSupport()));
    }

    @GetMapping("/export")
    @Operation(summary = "导出材料 Excel")
    @PreAuthorize("@ss.hasPermission('wms:material:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportMaterialExcel(@Valid WmsMaterialPageReqVO pageReqVO,
                                   HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(Integer.MAX_VALUE);
        PageResult<WmsMaterialRespVO> pageResult = materialService.getMaterialPage(pageReqVO);
        fillCreatorAndUpdaterNames(pageResult.getList());
        // 导出
        ExcelUtils.write(response, "材料.xls", "材料数据", WmsMaterialRespVO.class,
                pageResult.getList());
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新材料状态")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:material:update')")
    public CommonResult<Boolean> updateMaterialStatus(@RequestParam("id") Long id,
                                                      @RequestParam("status") Integer status) {
        materialService.updateMaterialStatus(id, status);
        return success(true);
    }

    @PutMapping("/batch-update-status")
    @Operation(summary = "批量更新材料状态")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @Parameter(name = "status", description = "状态", required = true)
    @PreAuthorize("@ss.hasPermission('wms:material:update')")
    public CommonResult<Boolean> batchUpdateMaterialStatus(@RequestParam("ids") List<Long> ids,
                                                           @RequestParam("status") Integer status) {
        materialService.batchUpdateMaterialStatus(ids, status);
        return success(true);
    }

    /**
     * 填充创建人和更新人昵称
     */
    private void fillCreatorAndUpdaterNames(List<WmsMaterialRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }

        Set<Long> creatorIds = list.stream()
                .map(WmsMaterialRespVO::getCreator)
                .filter(id -> id != null && !id.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());

        Set<Long> updaterIds = list.stream()
                .map(WmsMaterialRespVO::getUpdater)
                .filter(id -> id != null && !id.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());

        Set<Long> allUserIds = new java.util.HashSet<>();
        allUserIds.addAll(creatorIds);
        allUserIds.addAll(updaterIds);

        if (CollUtil.isNotEmpty(allUserIds)) {
            Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(allUserIds);
            for (WmsMaterialRespVO vo : list) {
                if (vo.getCreator() != null && !vo.getCreator().isEmpty()) {
                    Long creatorId = Long.parseLong(vo.getCreator());
                    AdminUserRespDTO creator = userMap.get(creatorId);
                    vo.setCreatorName(creator != null ? creator.getNickname() : null);
                }
                if (vo.getUpdater() != null && !vo.getUpdater().isEmpty()) {
                    Long updaterId = Long.parseLong(vo.getUpdater());
                    AdminUserRespDTO updater = userMap.get(updaterId);
                    vo.setUpdaterName(updater != null ? updater.getNickname() : null);
                }
            }
        }
    }

}

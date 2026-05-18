package cn.iocoder.yudao.module.wms.controller.admin.productcheck;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.*;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemSaveReqVO;
import cn.iocoder.yudao.module.wms.service.productcheck.WmsProductCheckService;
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

@Tag(name = "管理后台 - WMS 产品盘点")
@RestController
@RequestMapping("/wms/productcheck")
@Validated
public class WmsProductCheckController {

    @Resource
    private WmsProductCheckService productCheckService;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建产品盘点单")
    @PreAuthorize("@ss.hasPermission('wms:productCheck:create')")
    public CommonResult<Long> createProductCheck(@Valid @RequestBody WmsProductCheckSaveReqVO createReqVO) {
        Long id = productCheckService.createProductCheck(createReqVO);
        return success(id);
    }

    @PutMapping("/update")
    @Operation(summary = "更新产品盘点单")
    @PreAuthorize("@ss.hasPermission('wms:productCheck:update')")
    public CommonResult<Boolean> updateProductCheck(@Valid @RequestBody WmsProductCheckSaveReqVO updateReqVO) {
        productCheckService.updateProductCheck(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除产品盘点单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:productCheck:delete')")
    public CommonResult<Boolean> deleteProductCheck(@RequestParam("id") Long id) {
        productCheckService.deleteProductCheck(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得产品盘点单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:productCheck:query')")
    public CommonResult<WmsProductCheckRespVO> getProductCheck(@RequestParam("id") Long id) {
        WmsProductCheckRespVO productCheck = productCheckService.getProductCheck(id);
        return success(productCheck);
    }

    @GetMapping("/page")
    @Operation(summary = "获得产品盘点单分页")
    @PreAuthorize("@ss.hasPermission('wms:productCheck:query')")
    public CommonResult<PageResult<WmsProductCheckRespVO>> getProductCheckPage(@Valid WmsProductCheckPageReqVO pageReqVO) {
        PageResult<WmsProductCheckRespVO> pageResult = productCheckService.getProductCheckPage(pageReqVO);
        fillCreatorAndUpdaterNames(pageResult.getList());
        return success(pageResult);
    }

    @GetMapping("/export")
    @Operation(summary = "导出产品盘点单 Excel")
    @PreAuthorize("@ss.hasPermission('wms:productCheck:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProductCheckExcel(WmsProductCheckPageReqVO pageReqVO,
                                        HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        PageResult<WmsProductCheckRespVO> pageResult = productCheckService.getProductCheckPage(pageReqVO);
        fillCreatorAndUpdaterNames(pageResult.getList());
        ExcelUtils.write(response, "产品盘点单.xls", "产品盘点单数据", WmsProductCheckRespVO.class,
                pageResult.getList());
        response.flushBuffer();
    }

    @PutMapping("/confirm")
    @Operation(summary = "确认产品盘点单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:productCheck:confirm')")
    public CommonResult<Boolean> confirmProductCheck(@RequestParam("id") Long id) {
        productCheckService.confirmProductCheck(id);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "作废产品盘点单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:productCheck:cancel')")
    public CommonResult<Boolean> cancelProductCheck(@RequestParam("id") Long id,
                                                     @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        productCheckService.cancelProductCheck(id, cancelReason);
        return success(true);
    }

    @GetMapping("/item/list")
    @Operation(summary = "获得产品盘点单明细列表")
    @Parameter(name = "checkId", description = "盘点单ID", required = true)
    @PreAuthorize("@ss.hasPermission('wms:productCheck:query')")
    public CommonResult<List<WmsProductCheckItemRespVO>> getProductCheckItemList(@RequestParam("checkId") Long checkId) {
        List<WmsProductCheckItemRespVO> itemList = productCheckService.getProductCheckItemList(checkId);
        return success(itemList);
    }

    @PutMapping("/item/save")
    @Operation(summary = "保存产品盘点单明细")
    @PreAuthorize("@ss.hasPermission('wms:productCheck:update')")
    public CommonResult<Boolean> saveProductCheckItem(@Valid @RequestBody WmsProductCheckItemSaveReqVO saveReqVO) {
        productCheckService.saveProductCheckItem(saveReqVO);
        return success(true);
    }

    private void fillCreatorAndUpdaterNames(List<WmsProductCheckRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }

        Set<Long> creatorIds = list.stream()
                .map(WmsProductCheckRespVO::getCreator)
                .filter(id -> id != null && !id.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());

        Set<Long> updaterIds = list.stream()
                .map(WmsProductCheckRespVO::getUpdater)
                .filter(id -> id != null && !id.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());

        Set<Long> allUserIds = new java.util.HashSet<>();
        allUserIds.addAll(creatorIds);
        allUserIds.addAll(updaterIds);

        if (CollUtil.isNotEmpty(allUserIds)) {
            Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(allUserIds);
            for (WmsProductCheckRespVO vo : list) {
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

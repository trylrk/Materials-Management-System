package cn.iocoder.yudao.module.wms.controller.admin.productin;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.wms.controller.admin.product.vo.WmsProductPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.product.vo.WmsProductRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInSaveReqVO;
import cn.iocoder.yudao.module.wms.service.productin.WmsProductInService;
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

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;

@Tag(name = "管理后台 - WMS 产品入库")
@RestController
@RequestMapping("/wms/product-in")
@Validated
public class WmsProductInController {

    @Resource
    private WmsProductInService productInService;

    @PostMapping("/create")
    @Operation(summary = "创建入库单")
    @PreAuthorize("@ss.hasPermission('wms:productIn:create')")
    public CommonResult<Long> createProductIn(@Valid @RequestBody WmsProductInSaveReqVO createReqVO) {
        return CommonResult.success(productInService.createProductIn(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新入库单")
    @PreAuthorize("@ss.hasPermission('wms:productIn:update')")
    public CommonResult<Boolean> updateProductIn(@Valid @RequestBody WmsProductInSaveReqVO updateReqVO) {
        productInService.updateProductIn(updateReqVO);
        return CommonResult.success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除入库单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:productIn:delete')")
    public CommonResult<Boolean> deleteProductIn(@RequestParam("id") Long id) {
        productInService.deleteProductIn(id);
        return CommonResult.success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得入库单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:productIn:query')")
    public CommonResult<WmsProductInRespVO> getProductIn(@RequestParam("id") Long id) {
        return CommonResult.success(productInService.getProductIn(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得入库单分页")
    @PreAuthorize("@ss.hasPermission('wms:productIn:query')")
    public CommonResult<PageResult<WmsProductInRespVO>> getProductInPage(@Valid WmsProductInPageReqVO pageReqVO) {
        return CommonResult.success(productInService.getProductInPage(pageReqVO));
    }

    @GetMapping("/list-by-project")
    @Operation(summary = "根据项目ID获得入库单列表")
    @PreAuthorize("@ss.hasPermission('wms:productIn:query')")
    public CommonResult<List<WmsProductInRespVO>> getProductInListByProjectId(@RequestParam("projectId") Long projectId) {
        return CommonResult.success(productInService.getProductInListByProjectId(projectId));
    }


    @PutMapping("/confirm")
    @Operation(summary = "确认入库")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:productIn:confirm')")
    public CommonResult<Boolean> confirmProductIn(@RequestParam("id") Long id,
                                                  @RequestParam(value = "confirmRemark", required = false) String confirmRemark) {
        productInService.confirmProductIn(id, confirmRemark);
        return CommonResult.success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "作废入库")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:productIn:cancel')")
    public CommonResult<Boolean> cancelProductIn(@RequestParam("id") Long id) {
        productInService.cancelProductIn(id);
        return CommonResult.success(true);
    }

    @PutMapping("/batch-confirm")
    @Operation(summary = "批量确认入库")
    @PreAuthorize("@ss.hasPermission('wms:productIn:confirm')")
    public CommonResult<Boolean> batchConfirmProductIn(@RequestBody List<Long> ids) {
        productInService.batchConfirmProductIn(ids);
        return CommonResult.success(true);
    }

    @PutMapping("/batch-cancel")
    @Operation(summary = "批量作废入库")
    @PreAuthorize("@ss.hasPermission('wms:productIn:cancel')")
    public CommonResult<Boolean> batchCancelProductIn(@RequestBody List<Long> ids) {
        productInService.batchCancelProductIn(ids);
        return CommonResult.success(true);
    }

    @GetMapping("/export")
    @Operation(summary = "导出产品入库 Excel")
    @PreAuthorize("@ss.hasPermission('wms:productIn:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProductInExcel(@Valid WmsProductInPageReqVO pageReqVO,
                                     HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        PageResult<WmsProductInRespVO> pageResult = productInService.getProductInPage(pageReqVO);
        List<WmsProductInRespVO> list = pageResult.getList();
        ExcelUtils.write(response, "产品入库.xls", "入库数据", WmsProductInRespVO.class, list);
        response.flushBuffer();
    }

}

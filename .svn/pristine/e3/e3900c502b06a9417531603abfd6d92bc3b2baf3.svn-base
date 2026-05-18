package cn.iocoder.yudao.module.wms.controller.admin.product;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.wms.controller.admin.product.vo.*;
import cn.iocoder.yudao.module.wms.service.product.WmsProductService;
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
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - WMS 产品")
@RestController
@RequestMapping("/wms/product")
@Validated
public class WmsProductController {

    @Resource
    private WmsProductService productService;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建产品")
    @PreAuthorize("@ss.hasPermission('wms:product:create')")
    public CommonResult<Long> createProduct(@Valid @RequestBody WmsProductSaveReqVO createReqVO) {
        Long id = productService.createProduct(createReqVO);
        return success(id);
    }

    @PutMapping("/update")
    @Operation(summary = "更新产品")
    @PreAuthorize("@ss.hasPermission('wms:product:update')")
    public CommonResult<Boolean> updateProduct(@Valid @RequestBody WmsProductSaveReqVO updateReqVO) {
        productService.updateProduct(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除产品")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:delete')")
    public CommonResult<Boolean> deleteProduct(@RequestParam("id") Long id) {
        productService.deleteProduct(id);
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除产品")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:delete')")
    public CommonResult<Boolean> batchDeleteProduct(@RequestBody List<Long> ids) {
        productService.batchDeleteProduct(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得产品")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:query')")
    public CommonResult<WmsProductRespVO> getProduct(@RequestParam("id") Long id) {
        WmsProductRespVO product = productService.getProduct(id);
        return success(product);
    }

    @GetMapping("/page")
    @Operation(summary = "获得产品分页")
    @PreAuthorize("@ss.hasPermission('wms:product:query')")
    public CommonResult<PageResult<WmsProductRespVO>> getProductPage(@Valid WmsProductPageReqVO pageReqVO) {
        PageResult<WmsProductRespVO> pageResult = productService.getProductPage(pageReqVO);
        fillCreatorAndUpdaterNames(pageResult.getList());
        return success(pageResult);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得产品精简列表")
    public CommonResult<List<WmsProductSimpleRespVO>> getProductSimpleList() {
        return success(productService.getProductSimpleList());
    }

    @GetMapping("/export")
    @Operation(summary = "导出产品 Excel")
    @PreAuthorize("@ss.hasPermission('wms:product:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProductExcel(@Valid WmsProductPageReqVO pageReqVO,
                                   HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(Integer.MAX_VALUE);
        PageResult<WmsProductRespVO> pageResult = productService.getProductPage(pageReqVO);
        fillCreatorAndUpdaterNames(pageResult.getList());
        ExcelUtils.write(response, "产品.xls", "产品数据", WmsProductRespVO.class,
                pageResult.getList());
        response.flushBuffer();
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新产品状态")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:update')")
    public CommonResult<Boolean> updateProductStatus(@RequestParam("id") Long id,
                                                      @RequestParam("status") Integer status) {
        productService.updateProductStatus(id, status);
        return success(true);
    }

    @PutMapping("/batch-update-status")
    @Operation(summary = "批量更新产品状态")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @Parameter(name = "status", description = "状态", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:update')")
    public CommonResult<Boolean> batchUpdateProductStatus(@RequestParam("ids") List<Long> ids,
                                                          @RequestParam("status") Integer status) {
        productService.batchUpdateProductStatus(ids, status);
        return success(true);
    }

    @PutMapping("/transfer-stock")
    @Operation(summary = "分配库存到项目")
    @PreAuthorize("@ss.hasPermission('wms:product:transfer')")
    public CommonResult<Boolean> transferStock(@Valid @RequestBody WmsProductTransferReqVO transferReqVO) {
        productService.transferStock(transferReqVO);
        return success(true);
    }

    @GetMapping("/bom/list")
    @Operation(summary = "获得产品BOM列表")
    @Parameter(name = "productId", description = "产品ID", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:bom')")
    public CommonResult<List<WmsProductBomRespVO>> getProductBomList(@RequestParam("productId") Long productId) {
        List<WmsProductBomRespVO> bomList = productService.getProductBomList(productId);
        return success(bomList);
    }

    @PutMapping("/bom/save")
    @Operation(summary = "保存产品BOM")
    @PreAuthorize("@ss.hasPermission('wms:product:bom')")
    public CommonResult<Boolean> saveProductBom(@Valid @RequestBody WmsProductBomSaveReqVO bomSaveReqVO) {
        productService.saveProductBom(bomSaveReqVO);
        return success(true);
    }

    @GetMapping("/stock/list")
    @Operation(summary = "获得产品库存明细列表")
    @Parameter(name = "productId", description = "产品ID", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:query')")
    public CommonResult<List<WmsProductStockRespVO>> getProductStockList(@RequestParam("productId") Long productId) {
        List<WmsProductStockRespVO> stockList = productService.getProductStockList(productId);
        return success(stockList);
    }

    @GetMapping("/stock/detail")
    @Operation(summary = "获得产品库存明细列表(无权限)")
    @Parameter(name = "productId", description = "产品ID", required = true)
    public CommonResult<List<WmsProductStockRespVO>> getProductStockDetail(@RequestParam("productId") Long productId) {
        List<WmsProductStockRespVO> stockList = productService.getProductStockList(productId);
        return success(stockList);
    }

    @GetMapping("/stock/list-by-project")
    @Operation(summary = "根据项目ID获得产品库存列表")
    @PreAuthorize("@ss.hasPermission('wms:product:query')")
    public CommonResult<PageResult<WmsProductRespVO>> getProductStockListByProject(@Valid WmsProductPageReqVO pageReqVO) {
        PageResult<WmsProductRespVO> pageResult = productService.getProductPageByProject(pageReqVO);
        fillCreatorAndUpdaterNames(pageResult.getList());
        return success(pageResult);
    }

    @GetMapping("/stock/unallocated")
    @Operation(summary = "获得产品未分配库存数量")
    @Parameter(name = "productId", description = "产品ID", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:query')")
    public CommonResult<BigDecimal> getProductUnallocatedStock(@RequestParam("productId") Long productId) {
        BigDecimal unallocatedStock = productService.getProductUnallocatedStock(productId);
        return success(unallocatedStock);
    }

    @PostMapping("/stock/save")
    @Operation(summary = "保存产品库存明细")
    @PreAuthorize("@ss.hasPermission('wms:product:update')")
    public CommonResult<Long> saveProductStock(@Valid @RequestBody WmsProductStockSaveReqVO saveReqVO) {
        Long id = productService.saveProductStock(saveReqVO);
        return success(id);
    }

    @DeleteMapping("/stock/delete")
    @Operation(summary = "删除产品库存明细")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:product:update')")
    public CommonResult<Boolean> deleteProductStock(@RequestParam("id") Long id) {
        productService.deleteProductStock(id);
        return success(true);
    }

    @PutMapping("/stock/save-list")
    @Operation(summary = "批量保存产品库存明细")
    @PreAuthorize("@ss.hasPermission('wms:product:update')")
    public CommonResult<Boolean> saveProductStockList(@RequestParam("productId") Long productId,
                                                     @Valid @RequestBody List<WmsProductStockSaveReqVO> stockList) {
        productService.saveProductStockList(productId, stockList);
        return success(true);
    }

    private void fillCreatorAndUpdaterNames(List<WmsProductRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        
        Set<Long> creatorIds = list.stream()
                .map(WmsProductRespVO::getCreator)
                .filter(id -> id != null && !id.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());
        
        Set<Long> updaterIds = list.stream()
                .map(WmsProductRespVO::getUpdater)
                .filter(id -> id != null && !id.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());
        
        Set<Long> allUserIds = new java.util.HashSet<>();
        allUserIds.addAll(creatorIds);
        allUserIds.addAll(updaterIds);
        
        if (CollUtil.isNotEmpty(allUserIds)) {
            Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(allUserIds);
            for (WmsProductRespVO vo : list) {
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

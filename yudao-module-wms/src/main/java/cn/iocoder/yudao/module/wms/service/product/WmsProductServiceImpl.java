package cn.iocoder.yudao.module.wms.service.product;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.wms.controller.admin.product.vo.*;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductMaterialDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductStockDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductMaterialMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductStockMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.project.WmsProjectMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;
import static cn.iocoder.yudao.module.wms.enums.WmsProjectStatusEnum.IN_PROGRESS;

@Service
public class WmsProductServiceImpl implements WmsProductService {

    @Resource
    private WmsProductMapper productMapper;

    @Resource
    private WmsProductStockMapper productStockMapper;

    @Resource
    private WmsProductMaterialMapper productMaterialMapper;

    @Resource
    private WmsMaterialMapper materialMapper;

    @Resource
    private WmsUnitMapper unitMapper;

    @Resource
    private WmsProjectMapper projectMapper;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PRODUCT_TYPE, subType = WMS_PRODUCT_CREATE_SUB_TYPE, bizNo = "{{#_ret}}",
            success = WMS_PRODUCT_CREATE_SUCCESS)
    public Long createProduct(WmsProductSaveReqVO createReqVO) {
        validateProductNameUnique(null, createReqVO.getName());
        validateUnitExists(createReqVO.getUnitId());

        WmsProductDO product = new WmsProductDO();
        product.setName(createReqVO.getName());
        product.setUnitId(createReqVO.getUnitId());
        product.setSpec1(createReqVO.getSpec1());
        product.setSpec2(createReqVO.getSpec2());
        product.setSpec3(createReqVO.getSpec3());
        product.setPicture(createReqVO.getPicture());
        product.setRemark(createReqVO.getRemark());
        product.setStatus(1);

        if (createReqVO.getStockQty() != null && createReqVO.getStockQty().compareTo(BigDecimal.ZERO) > 0) {
            product.setTotalStock(createReqVO.getStockQty());
        } else {
            product.setTotalStock(BigDecimal.ZERO);
        }

        productMapper.insert(product);

        List<WmsProductSaveReqVO.StockAllocation> allocations = createReqVO.getStockAllocations();
        BigDecimal totalAllocated = BigDecimal.ZERO;

        if (allocations != null && !allocations.isEmpty()) {
            for (WmsProductSaveReqVO.StockAllocation allocation : allocations) {
                if (allocation.getProjectId() != null && allocation.getProjectId() > 0
                        && allocation.getStockQty() != null && allocation.getStockQty().compareTo(BigDecimal.ZERO) > 0) {
                    WmsProductStockDO stock = new WmsProductStockDO();
                    stock.setProductId(product.getId());
                    stock.setProjectId(allocation.getProjectId());
                    stock.setStockQty(allocation.getStockQty());
                    productStockMapper.insert(stock);
                    totalAllocated = totalAllocated.add(allocation.getStockQty());
                }
            }
        }

        BigDecimal stockQty = createReqVO.getStockQty() != null ? createReqVO.getStockQty() : BigDecimal.ZERO;
        BigDecimal unallocatedQty = stockQty.subtract(totalAllocated);

        if (unallocatedQty.compareTo(BigDecimal.ZERO) > 0) {
            WmsProductStockDO unallocatedStock = new WmsProductStockDO();
            unallocatedStock.setProductId(product.getId());
            unallocatedStock.setProjectId(0L);
            unallocatedStock.setStockQty(unallocatedQty);
            productStockMapper.insert(unallocatedStock);
        } else if (unallocatedQty.compareTo(BigDecimal.ZERO) < 0) {
            throw exception(PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH);
        }

        LogRecordContext.putVariable("product", product);
        return product.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PRODUCT_TYPE, subType = WMS_PRODUCT_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = WMS_PRODUCT_UPDATE_SUCCESS)
    public void updateProduct(WmsProductSaveReqVO updateReqVO) {
        WmsProductDO product = validateProductExists(updateReqVO.getId());
        validateProductNameUnique(updateReqVO.getId(), updateReqVO.getName());
        if (updateReqVO.getUnitId() != null) {
            validateUnitExists(updateReqVO.getUnitId());
        }

        WmsProductDO updateObj = new WmsProductDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setName(updateReqVO.getName());
        updateObj.setUnitId(updateReqVO.getUnitId());
        updateObj.setSpec1(updateReqVO.getSpec1());
        updateObj.setSpec2(updateReqVO.getSpec2());
        updateObj.setSpec3(updateReqVO.getSpec3());
        updateObj.setPicture(updateReqVO.getPicture());
        updateObj.setRemark(updateReqVO.getRemark());
        productMapper.updateById(updateObj);

        if (updateReqVO.getStockQty() != null) {
            BigDecimal originalTotalStock = product.getTotalStock() != null ? product.getTotalStock() : BigDecimal.ZERO;
            BigDecimal newTotalStock = updateReqVO.getStockQty();

            List<WmsProductStockDO> allStocks = getStockListWithoutTenantFilter(updateReqVO.getId());
            BigDecimal allocatedStockSum = allStocks.stream()
                    .filter(stock -> stock.getProjectId() != null && stock.getProjectId() > 0)
                    .map(WmsProductStockDO::getStockQty)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (newTotalStock.compareTo(allocatedStockSum) < 0) {
                throw exception(PRODUCT_TOTAL_STOCK_CANNOT_DECREASE);
            }

            if (newTotalStock.compareTo(originalTotalStock) > 0) {
                BigDecimal increaseQty = newTotalStock.subtract(originalTotalStock);
                WmsProductStockDO unallocatedStock = getStockByProductAndProjectWithoutTenantFilter(updateReqVO.getId(), 0L);

                if (unallocatedStock != null) {
                    BigDecimal newUnallocatedQty = unallocatedStock.getStockQty().add(increaseQty);
                    jdbcTemplate.update(
                            "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                            newUnallocatedQty, unallocatedStock.getId()
                    );
                } else {
                    Long tenantId = TenantContextHolder.getTenantId();
                    jdbcTemplate.update(
                            "INSERT INTO zn_wms_product_stock (product_id, project_id, stock_qty, deleted, tenant_id) VALUES (?, ?, ?, 0, ?)",
                            updateReqVO.getId(), 0L, increaseQty, tenantId
                    );
                }
            } else if (newTotalStock.compareTo(originalTotalStock) < 0) {
                BigDecimal decreaseQty = originalTotalStock.subtract(newTotalStock);
                WmsProductStockDO unallocatedStock = getStockByProductAndProjectWithoutTenantFilter(updateReqVO.getId(), 0L);

                if (unallocatedStock != null) {
                    BigDecimal currentUnallocated = unallocatedStock.getStockQty();
                    BigDecimal newUnallocatedQty = currentUnallocated.subtract(decreaseQty);

                    if (newUnallocatedQty.compareTo(BigDecimal.ZERO) < 0) {
                        newUnallocatedQty = BigDecimal.ZERO;
                    }

                    jdbcTemplate.update(
                            "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                            newUnallocatedQty, unallocatedStock.getId()
                    );
                }
            }

            jdbcTemplate.update(
                    "UPDATE zn_wms_product SET total_stock = ? WHERE id = ?",
                    newTotalStock, updateReqVO.getId()
            );
        }

        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(product, WmsProductSaveReqVO.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PRODUCT_TYPE, subType = WMS_PRODUCT_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_PRODUCT_DELETE_SUCCESS)
    public void deleteProduct(Long id) {
        WmsProductDO product = validateProductExists(id);
        if (product.getTotalStock() != null && product.getTotalStock().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(PRODUCT_STOCK_NOT_EMPTY);
        }
        productMapper.deleteById(id);
        productStockMapper.deleteByProductId(id);
        productMaterialMapper.deleteByProductId(id);
        LogRecordContext.putVariable("product", product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PRODUCT_TYPE, subType = WMS_PRODUCT_DELETE_SUB_TYPE, bizNo = "0",
            success = WMS_PRODUCT_BATCH_DELETE_SUCCESS)
    public void batchDeleteProduct(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            deleteProduct(id);
        }
    }

    @Override
    public WmsProductRespVO getProduct(Long id) {
        WmsProductDO product = productMapper.selectById(id);
        if (product == null) {
            return null;
        }
        return convertToRespVO(product);
    }

    @Override
    public PageResult<WmsProductRespVO> getProductPage(WmsProductPageReqVO pageReqVO) {
        PageResult<WmsProductDO> pageResult = productMapper.selectPage(pageReqVO);
        List<WmsProductRespVO> voList = pageResult.getList().stream()
                .map(this::convertToRespVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public List<WmsProductSimpleRespVO> getProductSimpleList() {
        List<WmsProductDO> list = productMapper.selectListByStatus(1);
        return list.stream()
                .map(product -> {
                    WmsProductSimpleRespVO vo = new WmsProductSimpleRespVO();
                    vo.setId(product.getId());
                    vo.setName(product.getName());
                    vo.setSpec1(product.getSpec1());
                    vo.setSpec2(product.getSpec2());
                    vo.setSpec3(product.getSpec3());
                    vo.setUnitId(product.getUnitId());
                    if (product.getUnitId() != null) {
                        WmsUnitDO unit = unitMapper.selectById(product.getUnitId());
                        if (unit != null) {
                            vo.setUnitName(unit.getName());
                        }
                    }
                    List<WmsProductStockDO> stocks = getStockListWithoutTenantFilter(product.getId());
                    BigDecimal totalStock = stocks.stream()
                            .map(WmsProductStockDO::getStockQty)
                            .filter(qty -> qty != null)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    vo.setStockQty(totalStock);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PRODUCT_TYPE, subType = WMS_UNIT_STATUS_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_UNIT_STATUS_SUCCESS)
    public void updateProductStatus(Long id, Integer status) {
        WmsProductDO product = validateProductExists(id);
        WmsProductDO updateObj = new WmsProductDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        productMapper.updateById(updateObj);
        LogRecordContext.putVariable("product", product);
        LogRecordContext.putVariable("status", status == 1 ? "启用" : "禁用");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PRODUCT_TYPE, subType = WMS_UNIT_STATUS_SUB_TYPE, bizNo = "0",
            success = WMS_UNIT_BATCH_STATUS_SUCCESS)
    public void batchUpdateProductStatus(List<Long> ids, Integer status) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            updateProductStatus(id, status);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PRODUCT_TYPE, subType = WMS_PRODUCT_TRANSFER_SUB_TYPE, bizNo = "{{#transferReqVO.productId}}",
            success = WMS_PRODUCT_TRANSFER_SUCCESS)
    public void transferStock(WmsProductTransferReqVO transferReqVO) {
        WmsProductDO product = validateProductExists(transferReqVO.getProductId());
        if (transferReqVO.getTargetProjectId() == 0) {
            throw exception(PRODUCT_TRANSFER_TARGET_PROJECT_INVALID);
        }

        WmsProjectDO targetProject = getProjectWithoutTenantFilter(transferReqVO.getTargetProjectId());
        if (targetProject == null || targetProject.getProjectStatus() != IN_PROGRESS.getValue()) {
            throw exception(PRODUCT_TRANSFER_TARGET_PROJECT_INVALID);
        }

        Optional<WmsProductStockDO> unallocatedOpt = Optional.ofNullable(
                getStockByProductAndProjectWithoutTenantFilter(transferReqVO.getProductId(), 0L));
        if (!unallocatedOpt.isPresent() || unallocatedOpt.get().getStockQty().compareTo(transferReqVO.getTransferQty()) < 0) {
            throw exception(PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH);
        }

        BigDecimal transferQty = transferReqVO.getTransferQty();
        WmsProductStockDO unallocated = unallocatedOpt.get();

        BigDecimal newUnallocatedQty = unallocated.getStockQty().subtract(transferQty);
        jdbcTemplate.update(
                "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                newUnallocatedQty, unallocated.getId()
        );

        List<Map<String, Object>> existResults = jdbcTemplate.queryForList(
                "SELECT id FROM zn_wms_product_stock WHERE product_id = ? AND project_id = ? LIMIT 1",
                transferReqVO.getProductId(), transferReqVO.getTargetProjectId()
        );

        if (!existResults.isEmpty()) {
            Long existId = ((Number) existResults.get(0).get("id")).longValue();
            jdbcTemplate.update(
                    "UPDATE zn_wms_product_stock SET deleted = 0, stock_qty = stock_qty + ? WHERE id = ?",
                    transferQty, existId
            );
        } else {
            Long tenantId = TenantContextHolder.getTenantId();
            jdbcTemplate.update(
                    "INSERT INTO zn_wms_product_stock (product_id, project_id, stock_qty, deleted, tenant_id) VALUES (?, ?, ?, 0, ?)",
                    transferReqVO.getProductId(), transferReqVO.getTargetProjectId(), transferQty, tenantId
            );
        }

        List<WmsProductStockDO> allStocks = getStockListWithoutTenantFilter(transferReqVO.getProductId());
        BigDecimal actualTotalStock = allStocks.stream()
                .map(WmsProductStockDO::getStockQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        jdbcTemplate.update(
                "UPDATE zn_wms_product SET total_stock = ? WHERE id = ?",
                actualTotalStock, transferReqVO.getProductId()
        );

        LogRecordContext.putVariable("productName", product.getName());
        LogRecordContext.putVariable("transferQty", transferQty);
        LogRecordContext.putVariable("projectName", targetProject.getName());
    }


    @Override
    public List<WmsProductBomRespVO> getProductBomList(Long productId) {
        validateProductExists(productId);
        List<WmsProductMaterialDO> bomList = productMaterialMapper.selectListByProductId(productId);
        List<WmsProductBomRespVO> voList = new ArrayList<>();
        for (WmsProductMaterialDO bom : bomList) {
            WmsProductBomRespVO vo = BeanUtils.toBean(bom, WmsProductBomRespVO.class);
            WmsMaterialDO material = materialMapper.selectById(bom.getMaterialId());
            if (material != null) {
                vo.setMaterialName(material.getName());
            }
            WmsUnitDO unit = unitMapper.selectById(bom.getUnitId());
            if (unit != null) {
                vo.setUnitName(unit.getName());
            }
            voList.add(vo);
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PRODUCT_TYPE, subType = WMS_PRODUCT_BOM_UPDATE_SUB_TYPE, bizNo = "{{#bomSaveReqVO.productId}}",
            success = WMS_PRODUCT_BOM_UPDATE_SUCCESS)
    public void saveProductBom(WmsProductBomSaveReqVO bomSaveReqVO) {
        WmsProductDO product = validateProductExists(bomSaveReqVO.getProductId());

        List<WmsProductMaterialDO> existList = productMaterialMapper.selectListByProductId(bomSaveReqVO.getProductId());
        Map<Long, WmsProductMaterialDO> existMap = existList.stream()
                .collect(Collectors.toMap(WmsProductMaterialDO::getMaterialId, o -> o, (a, b) -> a));

        Set<Long> incomingMaterialIds = new HashSet<>();
        for (WmsProductBomSaveReqVO.BomItem item : bomSaveReqVO.getItems()) {
            if (!incomingMaterialIds.add(item.getMaterialId())) {
                throw exception(PRODUCT_BOM_MATERIAL_DUPLICATE);
            }
            if (item.getUnitQty() == null || item.getUnitQty().compareTo(BigDecimal.ZERO) <= 0) {
                throw exception(PRODUCT_BOM_UNIT_QTY_INVALID);
            }

            WmsProductMaterialDO exist = existMap.get(item.getMaterialId());
            if (exist != null) {
                exist.setUnitId(item.getUnitId());
                exist.setUnitQty(item.getUnitQty());
                exist.setRemark(item.getRemark());
                productMaterialMapper.updateById(exist);
            } else {
                WmsProductMaterialDO bom = new WmsProductMaterialDO();
                bom.setProductId(bomSaveReqVO.getProductId());
                bom.setMaterialId(item.getMaterialId());
                bom.setUnitId(item.getUnitId());
                bom.setUnitQty(item.getUnitQty());
                bom.setRemark(item.getRemark());
                productMaterialMapper.insert(bom);
            }
        }

        for (WmsProductMaterialDO exist : existList) {
            if (!incomingMaterialIds.contains(exist.getMaterialId())) {
                productMaterialMapper.deleteById(exist.getId());
            }
        }

        LogRecordContext.putVariable("productName", product.getName());
        LogRecordContext.putVariable("bomSaveReqVO", bomSaveReqVO);
    }

    @Override
    public List<WmsProductStockRespVO> getProductStockList(Long productId) {
        validateProductExists(productId);
        List<WmsProductStockDO> stockList = getStockListWithoutTenantFilter(productId);
        List<WmsProductStockRespVO> voList = new ArrayList<>();
        for (WmsProductStockDO stock : stockList) {
            WmsProductStockRespVO vo = BeanUtils.toBean(stock, WmsProductStockRespVO.class);
            if (stock.getProjectId() != null && stock.getProjectId() > 0) {
                WmsProjectDO project = projectMapper.selectById(stock.getProjectId());
                if (project != null) {
                    vo.setProjectName(project.getName());
                    vo.setProjectCode(project.getCode());
                }
            } else {
                vo.setProjectName("未分配");
            }
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public BigDecimal getProductUnallocatedStock(Long productId) {
        validateProductExists(productId);
        Optional<WmsProductStockDO> unallocatedStock = Optional.ofNullable(
                getStockByProductAndProjectWithoutTenantFilter(productId, 0L));
        return unallocatedStock.map(WmsProductStockDO::getStockQty).orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveProductStock(WmsProductStockSaveReqVO saveReqVO) {
        validateProductExists(saveReqVO.getProductId());

        if (saveReqVO.getProjectId() > 0) {
            WmsProjectDO project = getProjectWithoutTenantFilter(saveReqVO.getProjectId());
            if (project == null) {
                throw exception(PROJECT_NOT_EXISTS);
            }
            if (project.getProjectStatus() != IN_PROGRESS.getValue()) {
                throw exception(PRODUCT_STOCK_PROJECT_NOT_IN_PROGRESS);
            }
        }

        if (saveReqVO.getId() != null) {
            WmsProductStockDO existStock = productStockMapper.selectById(saveReqVO.getId());
            if (existStock == null) {
                throw exception(PRODUCT_STOCK_NOT_EXISTS);
            }
            if (!existStock.getProductId().equals(saveReqVO.getProductId())) {
                throw exception(PRODUCT_STOCK_NOT_EXISTS);
            }

            BigDecimal originalQty = existStock.getStockQty() != null ? existStock.getStockQty() : BigDecimal.ZERO;
            BigDecimal newQty = saveReqVO.getStockQty() != null ? saveReqVO.getStockQty() : BigDecimal.ZERO;
            BigDecimal change = newQty.subtract(originalQty);

            jdbcTemplate.update(
                    "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                    newQty, existStock.getId()
            );

            if (change.compareTo(BigDecimal.ZERO) > 0) {
                WmsProductStockDO unallocatedStock = getStockByProductAndProjectWithoutTenantFilter(
                        saveReqVO.getProductId(), 0L);
                if (unallocatedStock != null) {
                    BigDecimal newUnallocatedQty = unallocatedStock.getStockQty().subtract(change);
                    if (newUnallocatedQty.compareTo(BigDecimal.ZERO) < 0) {
                        throw exception(PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH);
                    }
                    jdbcTemplate.update(
                            "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                            newUnallocatedQty, unallocatedStock.getId()
                    );
                } else {
                    throw exception(PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH);
                }
            } else if (change.compareTo(BigDecimal.ZERO) < 0) {
                WmsProductStockDO unallocatedStock = getStockByProductAndProjectWithoutTenantFilter(
                        saveReqVO.getProductId(), 0L);
                BigDecimal increaseQty = change.abs();
                if (unallocatedStock != null) {
                    BigDecimal newUnallocatedQty = unallocatedStock.getStockQty().add(increaseQty);
                    jdbcTemplate.update(
                            "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                            newUnallocatedQty, unallocatedStock.getId()
                    );
                } else {
                    Long tenantId = TenantContextHolder.getTenantId();
                    jdbcTemplate.update(
                            "INSERT INTO zn_wms_product_stock (product_id, project_id, stock_qty, tenant_id) VALUES (?, ?, ?, ?)",
                            saveReqVO.getProductId(), 0L, increaseQty, tenantId
                    );
                }
            }

            jdbcTemplate.update(
                    "UPDATE zn_wms_product SET total_stock = ? WHERE id = ?",
                    newQty, saveReqVO.getProductId()
            );

            return saveReqVO.getId();
        } else {
            Long newProjectId = saveReqVO.getProjectId() != null ? saveReqVO.getProjectId() : 0L;
            BigDecimal newStockQty = saveReqVO.getStockQty() != null ? saveReqVO.getStockQty() : BigDecimal.ZERO;

            List<Map<String, Object>> existResults = jdbcTemplate.queryForList(
                    "SELECT id, deleted FROM zn_wms_product_stock WHERE product_id = ? AND project_id = ? LIMIT 1",
                    saveReqVO.getProductId(), newProjectId
            );

            if (!existResults.isEmpty()) {
                Long existId = ((Number) existResults.get(0).get("id")).longValue();
                jdbcTemplate.update(
                        "UPDATE zn_wms_product_stock SET deleted = 0, stock_qty = stock_qty + ? WHERE id = ?",
                        newStockQty, existId
                );

                if (newProjectId > 0) {
                    WmsProductStockDO unallocatedStock = getStockByProductAndProjectWithoutTenantFilter(
                            saveReqVO.getProductId(), 0L);
                    if (unallocatedStock != null) {
                        BigDecimal newUnallocatedQty = unallocatedStock.getStockQty().subtract(newStockQty);
                        if (newUnallocatedQty.compareTo(BigDecimal.ZERO) < 0) {
                            throw exception(PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH);
                        }
                        jdbcTemplate.update(
                                "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                                newUnallocatedQty, unallocatedStock.getId()
                        );
                    } else {
                        throw exception(PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH);
                    }
                }

                List<WmsProductStockDO> allStocks = getStockListWithoutTenantFilter(saveReqVO.getProductId());
                BigDecimal actualTotalStock = allStocks.stream()
                        .map(WmsProductStockDO::getStockQty)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                jdbcTemplate.update(
                        "UPDATE zn_wms_product SET total_stock = ? WHERE id = ?",
                        actualTotalStock, saveReqVO.getProductId()
                );

                return existId;
            }

            if (newProjectId > 0) {
                WmsProductStockDO unallocatedStock = getStockByProductAndProjectWithoutTenantFilter(
                        saveReqVO.getProductId(), 0L);
                if (unallocatedStock != null) {
                    BigDecimal newUnallocatedQty = unallocatedStock.getStockQty().subtract(newStockQty);
                    if (newUnallocatedQty.compareTo(BigDecimal.ZERO) < 0) {
                        throw exception(PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH);
                    }
                    jdbcTemplate.update(
                            "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                            newUnallocatedQty, unallocatedStock.getId()
                    );
                } else {
                    throw exception(PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH);
                }
            }

            WmsProductStockDO newStock = new WmsProductStockDO();
            newStock.setProductId(saveReqVO.getProductId());
            newStock.setProjectId(newProjectId);
            newStock.setStockQty(newStockQty);
            productStockMapper.insert(newStock);

            if (newProjectId > 0) {
                List<WmsProductStockDO> allStocks = getStockListWithoutTenantFilter(saveReqVO.getProductId());
                BigDecimal actualTotalStock = allStocks.stream()
                        .map(WmsProductStockDO::getStockQty)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                jdbcTemplate.update(
                        "UPDATE zn_wms_product SET total_stock = ? WHERE id = ?",
                        actualTotalStock, saveReqVO.getProductId()
                );
            }

            return newStock.getId();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProductStock(Long id) {
        List<Map<String, Object>> stockResults = jdbcTemplate.queryForList(
                "SELECT id, product_id, project_id, stock_qty, deleted FROM zn_wms_product_stock WHERE id = ? AND deleted = 0 LIMIT 1",
                id
        );
        if (stockResults.isEmpty()) {
            throw exception(PRODUCT_STOCK_NOT_EXISTS);
        }

        Map<String, Object> stockRow = stockResults.get(0);
        BigDecimal deleteQty = stockRow.get("stock_qty") != null
                ? new BigDecimal(stockRow.get("stock_qty").toString())
                : BigDecimal.ZERO;
        Long productId = ((Number) stockRow.get("product_id")).longValue();

        jdbcTemplate.update(
                "UPDATE zn_wms_product_stock SET stock_qty = 0, deleted = 1 WHERE id = ?",
                id
        );

        if (deleteQty.compareTo(BigDecimal.ZERO) > 0) {
            List<Map<String, Object>> unallocatedResults = jdbcTemplate.queryForList(
                    "SELECT id, stock_qty FROM zn_wms_product_stock WHERE product_id = ? AND project_id = 0 AND deleted = 0 LIMIT 1",
                    productId
            );

            if (!unallocatedResults.isEmpty()) {
                Long unallocatedId = ((Number) unallocatedResults.get(0).get("id")).longValue();
                BigDecimal unallocatedQty = unallocatedResults.get(0).get("stock_qty") != null
                        ? new BigDecimal(unallocatedResults.get(0).get("stock_qty").toString())
                        : BigDecimal.ZERO;
                BigDecimal newUnallocatedQty = unallocatedQty.add(deleteQty);
                jdbcTemplate.update(
                        "UPDATE zn_wms_product_stock SET stock_qty = ? WHERE id = ?",
                        newUnallocatedQty, unallocatedId
                );
            } else {
                Long tenantId = TenantContextHolder.getTenantId();
                jdbcTemplate.update(
                        "INSERT INTO zn_wms_product_stock (product_id, project_id, stock_qty, deleted, create_time, update_time, tenant_id) VALUES (?, 0, ?, 0, NOW(), NOW(), ?)",
                        productId, deleteQty, tenantId
                );
            }
        }

        List<WmsProductStockDO> allStocks = getStockListWithoutTenantFilter(productId);
        BigDecimal actualTotalStock = allStocks.stream()
                .map(WmsProductStockDO::getStockQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        jdbcTemplate.update(
                "UPDATE zn_wms_product SET total_stock = ? WHERE id = ?",
                actualTotalStock, productId
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProductStockList(Long productId, List<WmsProductStockSaveReqVO> stockList) {
        validateProductExists(productId);

        WmsProductDO product = productMapper.selectById(productId);
        if (product.getTotalStock() == null) {
            product.setTotalStock(BigDecimal.ZERO);
        }

        if (CollUtil.isEmpty(stockList)) {
            throw exception(PRODUCT_STOCK_LIST_EMPTY);
        }

        BigDecimal totalStockQty = stockList.stream()
                .map(WmsProductStockSaveReqVO::getStockQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (product.getTotalStock().compareTo(totalStockQty) != 0) {
            throw exception(PRODUCT_STOCK_TOTAL_MISMATCH, product.getTotalStock(), totalStockQty);
        }

        Set<Long> projectIds = new HashSet<>();
        for (WmsProductStockSaveReqVO item : stockList) {
            if (!projectIds.add(item.getProjectId())) {
                throw exception(PRODUCT_STOCK_PROJECT_DUPLICATE);
            }

            if (item.getProjectId() > 0) {
                WmsProjectDO project = projectMapper.selectById(item.getProjectId());
                if (project == null) {
                    throw exception(PROJECT_NOT_EXISTS);
                }
                if (project.getProjectStatus() != IN_PROGRESS.getValue()) {
                    throw exception(PRODUCT_STOCK_PROJECT_NOT_IN_PROGRESS);
                }
            }
        }

        List<WmsProductStockDO> existingStocks = getStockListWithoutTenantFilter(productId);
        for (WmsProductStockDO existingStock : existingStocks) {
            productStockMapper.deleteById(existingStock.getId());
        }

        for (WmsProductStockSaveReqVO item : stockList) {
            WmsProductStockDO stock = new WmsProductStockDO();
            stock.setProductId(productId);
            stock.setProjectId(item.getProjectId());
            stock.setStockQty(item.getStockQty());
            productStockMapper.insert(stock);
        }
    }

    @Override
    public PageResult<WmsProductRespVO> getProductPageByProject(WmsProductPageReqVO pageReqVO) {
        if (pageReqVO.getProjectId() == null) {
            return PageResult.empty();
        }

        List<WmsProductStockDO> stockList = productStockMapper.selectListByProjectId(pageReqVO.getProjectId());
        if (CollUtil.isEmpty(stockList)) {
            return PageResult.empty();
        }

        Map<Long, BigDecimal> stockMap = stockList.stream()
                .filter(s -> s.getProductId() != null)
                .collect(Collectors.toMap(WmsProductStockDO::getProductId, WmsProductStockDO::getStockQty, (a, b) -> a));

        Set<Long> productIds = stockMap.keySet();
        if (CollUtil.isEmpty(productIds)) {
            return PageResult.empty();
        }

        PageResult<WmsProductDO> pageResult = productMapper.selectPageByIds(pageReqVO, productIds);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }

        List<WmsProductRespVO> voList = pageResult.getList().stream()
                .map(product -> {
                    WmsProductRespVO vo = convertToRespVO(product);
                    vo.setProjectStock(stockMap.get(product.getId()));
                    return vo;
                })
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    private WmsProductDO validateProductExists(Long id) {
        WmsProductDO product = productMapper.selectById(id);
        if (product == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        return product;
    }

    private void validateProductNameUnique(Long id, String name) {
        if (StrUtil.isBlank(name)) {
            return;
        }
        WmsProductDO product = productMapper.selectByName(name);
        if (product == null) {
            return;
        }
        if (id == null || !product.getId().equals(id)) {
            throw exception(PRODUCT_NAME_DUPLICATE);
        }
    }

    private void validateUnitExists(Long unitId) {
        if (unitId == null) {
            return;
        }
        WmsUnitDO unit = unitMapper.selectById(unitId);
        if (unit == null) {
            throw exception(PRODUCT_UNIT_NOT_EXISTS);
        }
    }

    private void updateProductTotalStock(Long productId) {
        List<WmsProductStockDO> stocks = getStockListWithoutTenantFilter(productId);
        BigDecimal totalStock = stocks.stream()
                .map(WmsProductStockDO::getStockQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        WmsProductDO updateObj = new WmsProductDO();
        updateObj.setId(productId);
        updateObj.setTotalStock(totalStock);
        productMapper.updateById(updateObj);
    }

    private WmsProductRespVO convertToRespVO(WmsProductDO product) {
        WmsProductRespVO respVO = BeanUtils.toBean(product, WmsProductRespVO.class);

        WmsUnitDO unit = unitMapper.selectById(product.getUnitId());
        if (unit != null) {
            respVO.setUnitName(unit.getName());
        }

        List<WmsProductStockDO> stockList = getStockListWithoutTenantFilter(product.getId());
        BigDecimal unallocatedStock = stockList.stream()
                .filter(stock -> stock.getProjectId() == null || stock.getProjectId() == 0L)
                .map(WmsProductStockDO::getStockQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        respVO.setUnallocatedStock(unallocatedStock);

        BigDecimal totalStock = stockList.stream()
                .map(WmsProductStockDO::getStockQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        respVO.setTotalStock(totalStock);

        StringBuilder specBuilder = new StringBuilder();
        if (StrUtil.isNotBlank(product.getSpec1())) {
            specBuilder.append(product.getSpec1());
        }
        if (StrUtil.isNotBlank(product.getSpec2())) {
            if (specBuilder.length() > 0) specBuilder.append(" * ");
            specBuilder.append(product.getSpec2());
        }
        if (StrUtil.isNotBlank(product.getSpec3())) {
            if (specBuilder.length() > 0) specBuilder.append(" * ");
            specBuilder.append(product.getSpec3());
        }
        respVO.setSpec(specBuilder.toString());
        respVO.setStatusName(product.getStatus() != null && product.getStatus() == 1 ? "启用" : "禁用");


        return respVO;
    }

    private List<WmsProductStockDO> getStockListWithoutTenantFilter(Long productId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "SELECT id, product_id, project_id, stock_qty, create_time, update_time, creator, updater, tenant_id FROM zn_wms_product_stock WHERE product_id = ? AND deleted = 0",
                productId
        );
        List<WmsProductStockDO> stockList = new ArrayList<>();
        for (Map<String, Object> row : results) {
            WmsProductStockDO stock = new WmsProductStockDO();
            stock.setId(((Number) row.get("id")).longValue());
            stock.setProductId(((Number) row.get("product_id")).longValue());
            Object projectIdObj = row.get("project_id");
            stock.setProjectId(projectIdObj != null ? ((Number) projectIdObj).longValue() : null);
            Object stockQtyObj = row.get("stock_qty");
            stock.setStockQty(stockQtyObj != null ? new BigDecimal(stockQtyObj.toString()) : null);
            stockList.add(stock);
        }
        return stockList;
    }

    private WmsProductStockDO getStockByProductAndProjectWithoutTenantFilter(Long productId, Long projectId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "SELECT id, product_id, project_id, stock_qty, create_time, update_time, creator, updater, tenant_id FROM zn_wms_product_stock WHERE product_id = ? AND project_id = ? AND deleted = 0 LIMIT 1",
                productId, projectId
        );
        if (results.isEmpty()) {
            return null;
        }
        Map<String, Object> row = results.get(0);
        WmsProductStockDO stock = new WmsProductStockDO();
        stock.setId(((Number) row.get("id")).longValue());
        stock.setProductId(((Number) row.get("product_id")).longValue());
        Object projectIdObj = row.get("project_id");
        stock.setProjectId(projectIdObj != null ? ((Number) projectIdObj).longValue() : null);
        Object stockQtyObj = row.get("stock_qty");
        stock.setStockQty(stockQtyObj != null ? new BigDecimal(stockQtyObj.toString()) : null);
        return stock;
    }

    private WmsProjectDO getProjectWithoutTenantFilter(Long projectId) {
        List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "SELECT id, code, name, project_status FROM zn_wms_project WHERE id = ? LIMIT 1",
                projectId
        );
        if (results.isEmpty()) {
            return null;
        }
        Map<String, Object> row = results.get(0);
        WmsProjectDO project = new WmsProjectDO();
        project.setId(((Number) row.get("id")).longValue());
        project.setCode((String) row.get("code"));
        project.setName((String) row.get("name"));
        Object projectStatusObj = row.get("project_status");
        project.setProjectStatus(projectStatusObj != null ? ((Number) projectStatusObj).intValue() : null);
        return project;
    }

}

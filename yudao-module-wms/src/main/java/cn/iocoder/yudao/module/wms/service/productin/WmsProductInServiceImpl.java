package cn.iocoder.yudao.module.wms.service.productin;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.item.WmsProductInItemRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.item.WmsProductInItemSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductStockDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.productin.WmsProductInDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.productin.WmsProductInItemDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductStockMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.productin.WmsProductInItemMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.productin.WmsProductInMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.project.WmsProjectMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.wms.enums.WmsProductInStatusEnum;
import cn.iocoder.yudao.module.wms.enums.WmsProductInTypeEnum;
import cn.iocoder.yudao.module.wms.framework.exception.enums.ProductInErrorCodeConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

@Slf4j
@Service
@Validated
public class WmsProductInServiceImpl implements WmsProductInService {

    @Resource
    private WmsProductInMapper productInMapper;

    @Resource
    private WmsProductInItemMapper productInItemMapper;

    @Resource
    private WmsProjectMapper projectMapper;

    @Resource
    private WmsProductMapper productMapper;

    @Resource
    private WmsUnitMapper unitMapper;

    @Resource
    @Lazy
    private WmsProductStockMapper productStockMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProductIn(WmsProductInSaveReqVO createReqVO) {
        WmsProductInDO productIn = new WmsProductInDO();
        productIn.setInNo(generateInNo());
        productIn.setInType(createReqVO.getInType());
        productIn.setInTime(createReqVO.getInTime() != null ? createReqVO.getInTime() : LocalDate.now());
        productIn.setStatus(WmsProductInStatusEnum.DRAFT.getStatus());
        productIn.setRemark(createReqVO.getRemark());
        productIn.setApplyUser("系统用户");

        if (createReqVO.getProjectId() != null && createReqVO.getProjectId() > 0) {
            WmsProjectDO project = projectMapper.selectById(createReqVO.getProjectId());
            if (project != null) {
                productIn.setProjectId(project.getId());
                productIn.setProjectName(project.getName());
                productIn.setProjectCode(project.getCode());
            }
        } else {
            productIn.setProjectId(0L);
            productIn.setProjectName("未分配");
            productIn.setProjectCode("");
        }

        productInMapper.insert(productIn);

        for (WmsProductInItemSaveReqVO itemReq : createReqVO.getItems()) {
            WmsProductInItemDO item = new WmsProductInItemDO();
            item.setInId(productIn.getId());
            item.setProductId(itemReq.getProductId());
            item.setProjectId(itemReq.getProjectId());
            item.setInQty(itemReq.getInQty());
            item.setRemark(itemReq.getRemark());

            WmsProductDO product = productMapper.selectById(itemReq.getProductId());
            if (product != null) {
                item.setProductName(product.getName());
                item.setSpec1(product.getSpec1());
                item.setSpec2(product.getSpec2());
                item.setSpec3(product.getSpec3());
                WmsUnitDO unit = unitMapper.selectById(product.getUnitId());
                if (unit != null) {
                    item.setUnitName(unit.getName());
                }
            }

            productInItemMapper.insert(item);
        }

        return productIn.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProductIn(WmsProductInSaveReqVO updateReqVO) {
        WmsProductInDO productIn = validateProductInExists(updateReqVO.getId());

        productIn.setInType(updateReqVO.getInType());
        productIn.setInTime(updateReqVO.getInTime() != null ? updateReqVO.getInTime() : LocalDate.now());
        productIn.setRemark(updateReqVO.getRemark());

        if (updateReqVO.getProjectId() != null && updateReqVO.getProjectId() > 0) {
            WmsProjectDO project = projectMapper.selectById(updateReqVO.getProjectId());
            if (project != null) {
                productIn.setProjectId(project.getId());
                productIn.setProjectName(project.getName());
                productIn.setProjectCode(project.getCode());
            }
        } else {
            productIn.setProjectId(0L);
            productIn.setProjectName("未分配");
            productIn.setProjectCode("");
        }

        productInMapper.updateById(productIn);

        productInItemMapper.deleteByInId(updateReqVO.getId());

        for (WmsProductInItemSaveReqVO itemReq : updateReqVO.getItems()) {
            WmsProductInItemDO item = new WmsProductInItemDO();
            item.setInId(productIn.getId());
            item.setProductId(itemReq.getProductId());
            item.setProjectId(itemReq.getProjectId());
            item.setInQty(itemReq.getInQty());
            item.setRemark(itemReq.getRemark());

            WmsProductDO product = productMapper.selectById(itemReq.getProductId());
            if (product != null) {
                item.setProductName(product.getName());
                item.setSpec1(product.getSpec1());
                item.setSpec2(product.getSpec2());
                item.setSpec3(product.getSpec3());
                WmsUnitDO unit = unitMapper.selectById(product.getUnitId());
                if (unit != null) {
                    item.setUnitName(unit.getName());
                }
            }

            productInItemMapper.insert(item);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProductIn(Long id) {
        WmsProductInDO productIn = validateProductInExists(id);

        if (productIn.getStatus() != WmsProductInStatusEnum.DRAFT.getStatus()) {
            throw exception(ProductInErrorCodeConstants.PRODUCT_IN_CANNOT_DELETE);
        }

        productInItemMapper.deleteByInId(id);
        productInMapper.deleteById(id);
    }

    @Override
    public WmsProductInRespVO getProductIn(Long id) {
        WmsProductInDO productIn = productInMapper.selectById(id);
        if (productIn == null) {
            return null;
        }
        return convertToRespVO(productIn);
    }

    @Override
    public PageResult<WmsProductInRespVO> getProductInPage(WmsProductInPageReqVO pageReqVO) {
        PageResult<WmsProductInDO> pageResult;
        if (pageReqVO.getProjectId() != null) {
            List<Long> inIds;
            if (pageReqVO.getProjectId() == 0) {
                inIds = productInItemMapper.selectList(
                        new LambdaQueryWrapperX<WmsProductInItemDO>()
                                .isNull(WmsProductInItemDO::getProjectId)
                                .or()
                                .eq(WmsProductInItemDO::getProjectId, 0L))
                        .stream()
                        .map(WmsProductInItemDO::getInId)
                        .distinct()
                        .collect(Collectors.toList());
            } else {
                inIds = productInItemMapper.selectList(
                        new LambdaQueryWrapperX<WmsProductInItemDO>()
                                .eq(WmsProductInItemDO::getProjectId, pageReqVO.getProjectId()))
                        .stream()
                        .map(WmsProductInItemDO::getInId)
                        .distinct()
                        .collect(Collectors.toList());
            }
            pageResult = productInMapper.selectPageByIds(pageReqVO, inIds);
        } else {
            pageResult = productInMapper.selectPage(pageReqVO);
        }

        if (pageResult.getList().isEmpty()) {
            return new PageResult<>(new ArrayList<>(), pageResult.getTotal());
        }

        List<WmsProductInRespVO> voList = new ArrayList<>();
        for (WmsProductInDO productIn : pageResult.getList()) {
            voList.add(convertToRespVO(productIn));
        }
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public List<WmsProductInRespVO> getProductInListByProjectId(Long projectId) {
        List<WmsProductInDO> list = productInMapper.selectList(
                new LambdaQueryWrapper<WmsProductInDO>()
                        .eq(WmsProductInDO::getProjectId, projectId)
                        .orderByDesc(WmsProductInDO::getId)
        );

        List<WmsProductInRespVO> voList = new ArrayList<>();
        for (WmsProductInDO productIn : list) {
            voList.add(convertToRespVO(productIn));
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmProductIn(Long id, String confirmRemark) {
        WmsProductInDO productIn = validateProductInExists(id);

        if (productIn.getStatus() == WmsProductInStatusEnum.CONFIRMED.getStatus()) {
            return;
        }

        productIn.setStatus(WmsProductInStatusEnum.CONFIRMED.getStatus());
        productIn.setConfirmTime(LocalDateTime.now());
        productIn.setConfirmUser("系统用户");
        productIn.setConfirmRemark(confirmRemark);
        productInMapper.updateById(productIn);

        List<WmsProductInItemDO> items = productInItemMapper.selectByInId(id);
        for (WmsProductInItemDO item : items) {
            Long projectId = item.getProjectId() != null ? item.getProjectId() : 0L;
            log.info("确认入库单明细: itemId={}, productId={}, projectId={}, inQty={}",
                    item.getId(), item.getProductId(), projectId, item.getInQty());

            LambdaQueryWrapper<WmsProductStockDO> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WmsProductStockDO::getProductId, item.getProductId())
                       .eq(WmsProductStockDO::getProjectId, projectId);
            WmsProductStockDO stock = productStockMapper.selectOne(queryWrapper);

            if (stock != null) {
                stock.setStockQty(stock.getStockQty().add(item.getInQty()));
                productStockMapper.updateById(stock);
            } else {
                List<Map<String, Object>> deletedStockList = jdbcTemplate.queryForList(
                        "SELECT id FROM zn_wms_product_stock WHERE product_id = ? AND project_id = ? AND deleted = 1 LIMIT 1",
                        item.getProductId(), projectId);
                if (!deletedStockList.isEmpty()) {
                    Long deletedId = ((Number) deletedStockList.get(0).get("id")).longValue();
                    jdbcTemplate.update(
                            "UPDATE zn_wms_product_stock SET deleted = 0, stock_qty = ? WHERE id = ?",
                            item.getInQty(), deletedId);
                } else {
                    WmsProductStockDO newStock = new WmsProductStockDO();
                    newStock.setProductId(item.getProductId());
                    newStock.setProjectId(projectId);
                    newStock.setStockQty(item.getInQty());
                    productStockMapper.insert(newStock);
                }
            }

            WmsProductDO product = productMapper.selectById(item.getProductId());
            if (product != null) {
                BigDecimal currentTotalStock = product.getTotalStock() != null ? product.getTotalStock() : BigDecimal.ZERO;
                product.setTotalStock(currentTotalStock.add(item.getInQty()));
                productMapper.updateById(product);
            }
        }

        log.info("确认入库单: id={}, inNo={}, 项目={}", id, productIn.getInNo(), productIn.getProjectName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelProductIn(Long id) {
        WmsProductInDO productIn = validateProductInExists(id);

        if (productIn.getStatus() == WmsProductInStatusEnum.CANCELED.getStatus()) {
            throw exception(ProductInErrorCodeConstants.PRODUCT_IN_ALREADY_CANCELED);
        }

        if (productIn.getStatus() == WmsProductInStatusEnum.CONFIRMED.getStatus()) {
            List<WmsProductInItemDO> items = productInItemMapper.selectByInId(id);
            for (WmsProductInItemDO item : items) {
                Long projectId = item.getProjectId() != null ? item.getProjectId() : 0L;

                LambdaQueryWrapper<WmsProductStockDO> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(WmsProductStockDO::getProductId, item.getProductId())
                           .eq(WmsProductStockDO::getProjectId, projectId);
                WmsProductStockDO stock = productStockMapper.selectOne(queryWrapper);

                if (stock != null) {
                    stock.setStockQty(stock.getStockQty().subtract(item.getInQty()));
                    productStockMapper.updateById(stock);
                }

                WmsProductDO product = productMapper.selectById(item.getProductId());
                if (product != null) {
                    BigDecimal currentTotalStock = product.getTotalStock() != null ? product.getTotalStock() : BigDecimal.ZERO;
                    product.setTotalStock(currentTotalStock.subtract(item.getInQty()));
                    productMapper.updateById(product);
                }
            }
        }

        productIn.setStatus(WmsProductInStatusEnum.CANCELED.getStatus());
        productInMapper.updateById(productIn);

        log.info("作废入库单: id={}, inNo={}", id, productIn.getInNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchConfirmProductIn(List<Long> ids) {
        for (Long id : ids) {
            confirmProductIn(id, null);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCancelProductIn(List<Long> ids) {
        for (Long id : ids) {
            cancelProductIn(id);
        }
    }

    private WmsProductInDO validateProductInExists(Long id) {
        WmsProductInDO productIn = productInMapper.selectById(id);
        if (productIn == null) {
            throw exception(ErrorCodeConstants.PRODUCT_IN_NOT_EXISTS);
        }
        return productIn;
    }

    private WmsProductInRespVO convertToRespVO(WmsProductInDO productIn) {
        WmsProductInRespVO respVO = new WmsProductInRespVO();
        respVO.setId(productIn.getId());
        respVO.setInNo(productIn.getInNo());
        respVO.setProjectId(productIn.getProjectId());
        respVO.setProjectName(productIn.getProjectName());
        respVO.setProjectCode(productIn.getProjectCode());
        respVO.setInType(productIn.getInType());
        respVO.setInTypeName(WmsProductInTypeEnum.getNameByType(productIn.getInType()));
        respVO.setStatus(productIn.getStatus());
        respVO.setStatusName(WmsProductInStatusEnum.getNameByStatus(productIn.getStatus()));
        respVO.setInTime(productIn.getInTime());
        if (productIn.getInTime() != null) {
            respVO.setInTimeStr(productIn.getInTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
        respVO.setApplyUser(productIn.getApplyUser());
        respVO.setConfirmUser(productIn.getConfirmUser());
        respVO.setConfirmTime(productIn.getConfirmTime());
        respVO.setConfirmRemark(productIn.getConfirmRemark());
        respVO.setRemark(productIn.getRemark());
        respVO.setCreateTime(productIn.getCreateTime());

        List<WmsProductInItemDO> itemDOList = productInItemMapper.selectByInId(productIn.getId());
        List<WmsProductInItemRespVO> itemVOList = itemDOList.stream().map(itemDO -> {
            WmsProductInItemRespVO itemVO = new WmsProductInItemRespVO();
            itemVO.setId(itemDO.getId());
            itemVO.setInId(itemDO.getInId());
            itemVO.setProductId(itemDO.getProductId());
            itemVO.setProjectId(itemDO.getProjectId());
            if (itemDO.getProjectId() != null && itemDO.getProjectId() != 0L) {
                WmsProjectDO project = projectMapper.selectById(itemDO.getProjectId());
                if (project != null) {
                    itemVO.setProjectName(project.getName());
                }
            }
            itemVO.setProductName(itemDO.getProductName());
            itemVO.setSpec1(itemDO.getSpec1());
            itemVO.setSpec2(itemDO.getSpec2());
            itemVO.setSpec3(itemDO.getSpec3());
            itemVO.setUnitName(itemDO.getUnitName());
            itemVO.setInQty(itemDO.getInQty());
            itemVO.setRemark(itemDO.getRemark());
            return itemVO;
        }).collect(Collectors.toList());
        respVO.setItems(itemVOList);

        List<String> productNames = itemDOList.stream()
                .map(WmsProductInItemDO::getProductName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        respVO.setProductNames(String.join("、", productNames));

        List<Long> itemProjectIds = itemDOList.stream()
                .map(WmsProductInItemDO::getProjectId)
                .filter(Objects::nonNull)
                .filter(id -> id != 0L)
                .distinct()
                .collect(Collectors.toList());

        if (itemProjectIds.isEmpty()) {
            if (productIn.getProjectName() != null && !productIn.getProjectName().isEmpty()) {
                respVO.setProjectName(productIn.getProjectName());
            } else {
                respVO.setProjectName("未分配");
            }
        } else if (itemProjectIds.size() == 1) {
            WmsProjectDO project = projectMapper.selectById(itemProjectIds.get(0));
            if (project != null) {
                respVO.setProjectName(project.getName());
                respVO.setProjectId(project.getId());
                respVO.setProjectCode(project.getCode());
            }
        } else {
            List<String> projectNames = itemProjectIds.stream()
                    .map(projectMapper::selectById)
                    .filter(Objects::nonNull)
                    .map(WmsProjectDO::getName)
                    .collect(Collectors.toList());
            respVO.setProjectName(String.join("、", projectNames));
        }

        return respVO;
    }

    private String generateInNo() {
        String prefix = "IN";
        String date = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long tenantId = cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder.getTenantId();
        if (tenantId == null) {
            cn.iocoder.yudao.framework.security.core.LoginUser loginUser =
                cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUser();
            if (loginUser != null && loginUser.getTenantId() != null) {
                tenantId = loginUser.getTenantId();
            }
        }
        if (tenantId == null) {
            tenantId = 1L;
        }
        for (int i = 0; i < 3; i++) {
            Integer maxSeq = productInMapper.selectMaxSequenceByDate(date, tenantId);
            long count = (maxSeq != null ? maxSeq : 0) + 1;
            String inNo = String.format("%s%s%04d", prefix, date, count);
            if (productInMapper.selectByInNo(inNo) == null) {
                return inNo;
            }
        }
        throw new RuntimeException("生成入库单号失败，请稍后重试");
    }

}

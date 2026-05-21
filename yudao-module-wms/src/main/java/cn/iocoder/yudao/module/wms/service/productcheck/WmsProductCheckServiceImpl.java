package cn.iocoder.yudao.module.wms.service.productcheck;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.*;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.productcheck.WmsProductCheckDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.productcheck.WmsProductCheckItemDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductStockDO;
import cn.iocoder.yudao.module.wms.dal.mysql.productcheck.WmsProductCheckItemMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.productcheck.WmsProductCheckMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductStockMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.project.WmsProjectMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import cn.iocoder.yudao.module.wms.enums.WmsProductCheckBizStatusEnum;
import cn.iocoder.yudao.module.wms.framework.exception.enums.ProductCheckErrorCodeConstants;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemSaveReqVO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

@Slf4j
@Service
@Validated
public class WmsProductCheckServiceImpl implements WmsProductCheckService {

    @Resource
    private WmsProductCheckMapper productCheckMapper;

    @Resource
    private WmsProductCheckItemMapper productCheckItemMapper;

    @Resource
    private WmsProjectMapper projectMapper;

    @Resource
    private WmsProductMapper productMapper;

    @Resource
    private WmsProductStockMapper productStockMapper;

    @Resource
    private WmsUnitMapper unitMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProductCheck(WmsProductCheckSaveReqVO createReqVO) {
        WmsProductCheckDO productCheck = new WmsProductCheckDO();

        productCheck.setCheckNo(generateCheckNo());
        productCheck.setCheckDate(createReqVO.getCheckDate() != null ? createReqVO.getCheckDate() : LocalDateTime.now());
        productCheck.setBizStatus(WmsProductCheckBizStatusEnum.DRAFT.getStatus());
        productCheck.setStatus(WmsProductCheckBizStatusEnum.DRAFT.getStatus());
        productCheck.setRemark(createReqVO.getRemark());

        productCheckMapper.insert(productCheck);

        if (CollUtil.isNotEmpty(createReqVO.getItems())) {
            for (WmsProductCheckItemSaveReqVO itemReq : createReqVO.getItems()) {
                WmsProductCheckItemDO item = convertToItemDO(itemReq);
                item.setCheckId(productCheck.getId());
                productCheckItemMapper.insert(item);
            }
        }

        return productCheck.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProductCheck(WmsProductCheckSaveReqVO updateReqVO) {
        WmsProductCheckDO productCheck = validateProductCheckExists(updateReqVO.getId());

        if (productCheck.getBizStatus() != WmsProductCheckBizStatusEnum.DRAFT.getStatus()) {
            throw exception(ProductCheckErrorCodeConstants.PRODUCT_CHECK_CANNOT_UPDATE);
        }

        productCheck.setCheckDate(updateReqVO.getCheckDate() != null ? updateReqVO.getCheckDate() : productCheck.getCheckDate());
        productCheck.setRemark(updateReqVO.getRemark());

        productCheckMapper.updateById(productCheck);

        productCheckItemMapper.deleteByCheckId(updateReqVO.getId());

        if (CollUtil.isNotEmpty(updateReqVO.getItems())) {
            for (WmsProductCheckItemSaveReqVO itemReq : updateReqVO.getItems()) {
                WmsProductCheckItemDO item = convertToItemDO(itemReq);
                item.setCheckId(productCheck.getId());
                productCheckItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProductCheck(Long id) {
        // 校验单据是否存在
        WmsProductCheckDO productCheck = validateProductCheckExists(id);

        // 校验业务状态：只有草稿状态的单据才能删除
        if (productCheck.getBizStatus() != WmsProductCheckBizStatusEnum.DRAFT.getStatus()) {
            throw exception(ProductCheckErrorCodeConstants.PRODUCT_CHECK_CANNOT_DELETE);
        }

        // 删除明细数据
        productCheckItemMapper.deleteByCheckId(id);
        // 删除主表数据
        productCheckMapper.deleteById(id);
    }

    @Override
    public WmsProductCheckRespVO getProductCheck(Long id) {
        WmsProductCheckDO productCheck = productCheckMapper.selectById(id);
        if (productCheck == null) {
            return null;
        }
        return convertToRespVO(productCheck);
    }

    @Override
    public PageResult<WmsProductCheckRespVO> getProductCheckPage(WmsProductCheckPageReqVO pageReqVO) {
        PageResult<WmsProductCheckDO> pageResult = productCheckMapper.selectPage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return new PageResult<>(new ArrayList<>(), pageResult.getTotal());
        }

        List<WmsProductCheckRespVO> voList = new ArrayList<>();
        for (WmsProductCheckDO productCheck : pageResult.getList()) {
            voList.add(convertToRespVO(productCheck));
        }
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmProductCheck(Long id) {
        // 校验单据是否存在
        WmsProductCheckDO productCheck = validateProductCheckExists(id);

        // 校验业务状态：只有草稿状态的单据才能确认
        if (productCheck.getBizStatus() != WmsProductCheckBizStatusEnum.DRAFT.getStatus()) {
            throw exception(ProductCheckErrorCodeConstants.PRODUCT_CHECK_CANNOT_CONFIRM);
        }

        // 确认时更新产品库存
        List<WmsProductCheckItemDO> itemList = productCheckItemMapper.selectByCheckId(id);
        if (CollUtil.isNotEmpty(itemList)) {
            for (WmsProductCheckItemDO item : itemList) {
                updateProductStockFromItem(item);
            }
        }

        // 更新业务状态为已确认
        productCheck.setBizStatus(WmsProductCheckBizStatusEnum.CONFIRMED.getStatus());
        // 记录确认时间
        productCheck.setConfirmTime(LocalDateTime.now());
        productCheckMapper.updateById(productCheck);
    }

    /**
     * 根据盘点单明细更新产品库存
     */
    private void updateProductStockFromItem(WmsProductCheckItemDO item) {
        // 解析 stockDetails JSON
        if (item.getStockDetails() == null || item.getStockDetails().isEmpty()) {
            return;
        }

        try {
            List<cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemSaveReqVO.WmsProductCheckItemStockDetailSaveReqVO> stockDetailsList =
                cn.iocoder.yudao.framework.common.util.json.JsonUtils.parseArray(item.getStockDetails(),
                    cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemSaveReqVO.WmsProductCheckItemStockDetailSaveReqVO.class);

            if (CollUtil.isEmpty(stockDetailsList)) {
                return;
            }

            for (cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemSaveReqVO.WmsProductCheckItemStockDetailSaveReqVO detail : stockDetailsList) {
                if (detail.getProjectId() == null || detail.getActualQty() == null) {
                    continue;
                }

                // 更新产品库存
                LambdaUpdateWrapper<WmsProductStockDO> updateWrapper = Wrappers.lambdaUpdate();
                updateWrapper.eq(WmsProductStockDO::getProductId, item.getProductId())
                        .eq(WmsProductStockDO::getProjectId, detail.getProjectId())
                        .set(WmsProductStockDO::getStockQty, detail.getActualQty());

                int updated = productStockMapper.update(null, updateWrapper);

                // 如果没有更新到记录，说明该库存不存在，可以考虑新增
                if (updated == 0 && detail.getActualQty().compareTo(BigDecimal.ZERO) > 0) {
                    // 查询是否已存在
                    WmsProductStockDO existingStock = productStockMapper.selectByProductIdAndProjectId(
                            item.getProductId(), detail.getProjectId());
                    if (existingStock == null) {
                        // 新增库存记录
                        WmsProductStockDO newStock = new WmsProductStockDO();
                        newStock.setProductId(item.getProductId());
                        newStock.setProjectId(detail.getProjectId());
                        newStock.setStockQty(detail.getActualQty());
                        productStockMapper.insert(newStock);
                    }
                }
            }
        } catch (Exception e) {
            log.error("更新产品库存失败, itemId: {}, error: {}", item.getId(), e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelProductCheck(Long id, String cancelReason) {
        // 校验单据是否存在
        WmsProductCheckDO productCheck = validateProductCheckExists(id);

        // 校验业务状态：不能重复作废
        if (productCheck.getBizStatus() == WmsProductCheckBizStatusEnum.CANCELED.getStatus()) {
            throw exception(ProductCheckErrorCodeConstants.PRODUCT_CHECK_ALREADY_CANCELED);
        }

        // 更新业务状态为已作废
        productCheck.setBizStatus(WmsProductCheckBizStatusEnum.CANCELED.getStatus());
        // 记录作废时间和原因
        productCheck.setCancelTime(LocalDateTime.now());
        productCheck.setCancelReason(cancelReason);
        productCheckMapper.updateById(productCheck);
    }

    @Override
    public List<WmsProductCheckItemRespVO> getProductCheckItemList(Long checkId) {
        List<WmsProductCheckItemDO> itemList = productCheckItemMapper.selectByCheckId(checkId);
        if (CollUtil.isEmpty(itemList)) {
            return new ArrayList<>();
        }

        List<WmsProductCheckItemRespVO> voList = new ArrayList<>();
        for (WmsProductCheckItemDO item : itemList) {
            voList.add(convertToItemRespVO(item));
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProductCheckItem(WmsProductCheckItemSaveReqVO saveReqVO) {
        // 校验主表是否存在
        WmsProductCheckDO productCheck = validateProductCheckExists(saveReqVO.getCheckId());

        // 校验业务状态：只有草稿状态的单据才能保存明细
        if (productCheck.getBizStatus() != WmsProductCheckBizStatusEnum.DRAFT.getStatus()) {
            throw exception(ProductCheckErrorCodeConstants.PRODUCT_CHECK_CANNOT_SAVE_ITEM);
        }

        WmsProductCheckItemDO item;
        if (saveReqVO.getId() != null) {
            // 更新现有明细
            item = productCheckItemMapper.selectById(saveReqVO.getId());
            if (item == null) {
                throw exception(ProductCheckErrorCodeConstants.PRODUCT_CHECK_ITEM_NOT_EXISTS);
            }
        } else {
            // 新增明细
            item = new WmsProductCheckItemDO();
            item.setCheckId(productCheck.getId());
        }

        // 设置明细数据
        item.setProductId(saveReqVO.getProductId());
        item.setBookQty(saveReqVO.getBookQty());
        item.setActualQty(saveReqVO.getActualQty());
        // 自动计算差异数量
        item.setDeltaQty(saveReqVO.getDeltaQty() != null ? saveReqVO.getDeltaQty() :
                (saveReqVO.getActualQty().subtract(saveReqVO.getBookQty())));
        item.setRemark(saveReqVO.getRemark());
        item.setStatus(1);

        // 保存数据
        if (saveReqVO.getId() != null) {
            productCheckItemMapper.updateById(item);
        } else {
            productCheckItemMapper.insert(item);
        }
    }

    /**
     * 校验产品盘点单是否存在
     */
    private WmsProductCheckDO validateProductCheckExists(Long id) {
        WmsProductCheckDO productCheck = productCheckMapper.selectById(id);
        if (productCheck == null) {
            throw exception(ProductCheckErrorCodeConstants.PRODUCT_CHECK_NOT_EXISTS);
        }
        return productCheck;
    }

    /**
     * 将DO对象转换为RespVO
     */
    private WmsProductCheckRespVO convertToRespVO(WmsProductCheckDO productCheck) {
        if (productCheck == null) {
            return null;
        }

        WmsProductCheckRespVO respVO = new WmsProductCheckRespVO();
        respVO.setId(productCheck.getId());
        respVO.setCheckNo(productCheck.getCheckNo());
        respVO.setCheckDate(productCheck.getCheckDate());
        respVO.setProjectId(productCheck.getProjectId());
        respVO.setBizStatus(productCheck.getBizStatus());
        respVO.setBizStatusName(WmsProductCheckBizStatusEnum.getNameByStatus(productCheck.getBizStatus()));
        respVO.setStatus(productCheck.getStatus());
        respVO.setStatusName(productCheck.getStatus() == 1 ? "启用" : "禁用");
        respVO.setConfirmTime(productCheck.getConfirmTime());
        respVO.setCancelTime(productCheck.getCancelTime());
        respVO.setCancelReason(productCheck.getCancelReason());
        respVO.setRemark(productCheck.getRemark());
        respVO.setCreator(productCheck.getCreator());
        respVO.setCreateTime(productCheck.getCreateTime());
        respVO.setUpdater(productCheck.getUpdater());
        respVO.setUpdateTime(productCheck.getUpdateTime());

        // 填充项目信息
        if (productCheck.getProjectId() != null && productCheck.getProjectId() > 0) {
            WmsProjectDO project = projectMapper.selectById(productCheck.getProjectId());
            if (project != null) {
                respVO.setProjectName(project.getName());
                respVO.setProjectCode(project.getCode());
            }
        }

        // 填充明细列表
        List<WmsProductCheckItemDO> itemList = productCheckItemMapper.selectByCheckId(productCheck.getId());
        if (CollUtil.isNotEmpty(itemList)) {
            List<WmsProductCheckItemRespVO> itemVOList = new ArrayList<>();
            List<String> productNames = new ArrayList<>();
            for (WmsProductCheckItemDO item : itemList) {
                WmsProductCheckItemRespVO itemRespVO = convertToItemRespVO(item);
                itemVOList.add(itemRespVO);
                if (itemRespVO.getProductName() != null) {
                    productNames.add(itemRespVO.getProductName());
                }
            }
            respVO.setItems(itemVOList);
            respVO.setProductNames(String.join("、", productNames));
        }

        return respVO;
    }

    /**
     * 将明细DO对象转换为RespVO（关联查询产品信息）
     */
    private WmsProductCheckItemRespVO convertToItemRespVO(WmsProductCheckItemDO item) {
        if (item == null) {
            return null;
        }

        WmsProductCheckItemRespVO respVO = new WmsProductCheckItemRespVO();
        respVO.setId(item.getId());
        respVO.setCheckId(item.getCheckId());
        respVO.setProductId(item.getProductId());
        respVO.setBookQty(item.getBookQty());
        respVO.setActualQty(item.getActualQty());
        respVO.setDeltaQty(item.getDeltaQty());
        respVO.setRemark(item.getRemark());
        respVO.setStatus(item.getStatus());
        respVO.setCreateTime(item.getCreateTime());

        // 通过产品ID关联查询产品信息，填充产品名称和规格
        if (item.getProductId() != null) {
            WmsProductDO product = productMapper.selectById(item.getProductId());
            if (product != null) {
                respVO.setProductName(product.getName());
                respVO.setSpec1(product.getSpec1());
                respVO.setSpec2(product.getSpec2());
                respVO.setSpec3(product.getSpec3());

                // 填充单位名称
                if (product.getUnitId() != null) {
                    WmsUnitDO unit = unitMapper.selectById(product.getUnitId());
                    if (unit != null) {
                        respVO.setUnitName(unit.getName());
                    }
                }
            }
        }

        // 解析库存明细
        if (item.getStockDetails() != null && !item.getStockDetails().isEmpty()) {
            try {
                List<cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemRespVO.WmsProductCheckItemStockDetailRespVO> stockDetailsList =
                    cn.iocoder.yudao.framework.common.util.json.JsonUtils.parseArray(item.getStockDetails(),
                        cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemRespVO.WmsProductCheckItemStockDetailRespVO.class);
                respVO.setStockDetails(stockDetailsList);
            } catch (Exception e) {
                log.error("解析库存明细失败, itemId: {}, error: {}", item.getId(), e.getMessage());
            }
        }

        return respVO;
    }

    /**
     * 将明细请求对象转换为DO对象
     */
    private WmsProductCheckItemDO convertToItemDO(WmsProductCheckItemSaveReqVO itemReq) {
        WmsProductCheckItemDO item = new WmsProductCheckItemDO();
        item.setProductId(itemReq.getProductId());
        item.setBookQty(itemReq.getBookQty());
        item.setActualQty(itemReq.getActualQty());
        // 自动计算差异数量
        item.setDeltaQty(itemReq.getDeltaQty() != null ? itemReq.getDeltaQty() :
                (itemReq.getActualQty().subtract(itemReq.getBookQty())));
        item.setRemark(itemReq.getRemark());
        item.setStatus(1);

        // 保存库存明细JSON
        if (CollUtil.isNotEmpty(itemReq.getStockDetails())) {
            item.setStockDetails(cn.iocoder.yudao.framework.common.util.json.JsonUtils.toJsonString(itemReq.getStockDetails()));
        }

        // 注意：productName 和 unitName 不保存到 DO，只在转换 RespVO 时关联查询

        return item;
    }

    /**
     * 生成盘点单号
     */
    private String generateCheckNo() {
        return "PD" + System.currentTimeMillis();
    }

}

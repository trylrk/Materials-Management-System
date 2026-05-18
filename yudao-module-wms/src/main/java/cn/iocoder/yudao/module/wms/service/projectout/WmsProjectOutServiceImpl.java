package cn.iocoder.yudao.module.wms.service.projectout;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutItemSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutReviewReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialStockDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductStockDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.projectout.WmsProjectOutDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.projectout.WmsProjectOutItemDO;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialStockMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductStockMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.project.WmsProjectMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.projectout.WmsProjectOutItemMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.projectout.WmsProjectOutMapper;
import cn.iocoder.yudao.module.wms.enums.WmsItemTypeEnum;
import cn.iocoder.yudao.module.wms.enums.projectout.WmsProjectOutBizStatusEnum;
import cn.iocoder.yudao.module.wms.enums.projectout.WmsProjectOutItemTypeEnum;
import cn.iocoder.yudao.module.wms.enums.stockrecord.WmsStockRecordBizTypeEnum;
import cn.iocoder.yudao.module.wms.service.material.WmsMaterialService;
import cn.iocoder.yudao.module.wms.service.stockrecord.WmsStockRecordService;
import cn.iocoder.yudao.module.wms.service.stockrecord.dto.WmsStockRecordCreateReqDTO;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.MATERIAL_NOT_EXISTS;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PRODUCT_NOT_EXISTS;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_NOT_EXISTS;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_ITEM_DUPLICATE;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_ITEM_EMPTY;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_ITEM_TYPE_INVALID;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_MATERIAL_ONLY_SUPPORT_AUXILIARY;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_NOT_EXISTS;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_NO_DUPLICATE;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_PROJECT_NOT_IN_PROGRESS;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_REVIEW_COMMENT_REQUIRED;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_STATUS_NOT_DRAFT;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_STATUS_NOT_PENDING;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.PROJECT_OUT_STOCK_NOT_ENOUGH;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_APPROVE_SUB_TYPE;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_APPROVE_SUCCESS;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_CREATE_SUB_TYPE;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_CREATE_SUCCESS;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_DELETE_SUB_TYPE;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_DELETE_SUCCESS;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_REJECT_SUB_TYPE;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_REJECT_SUCCESS;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_SUBMIT_SUB_TYPE;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_SUBMIT_SUCCESS;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_TYPE;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_UPDATE_SUB_TYPE;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.WMS_PROJECT_OUT_UPDATE_SUCCESS;
import static cn.iocoder.yudao.module.wms.enums.WmsProjectStatusEnum.IN_PROGRESS;

@Service
@Validated
@Slf4j
public class WmsProjectOutServiceImpl implements WmsProjectOutService {

    @Resource
    private WmsProjectOutMapper projectOutMapper;
    @Resource
    private WmsProjectOutItemMapper projectOutItemMapper;
    @Resource
    private WmsProjectMapper projectMapper;
    @Resource
    private WmsProductMapper productMapper;
    @Resource
    private WmsProductStockMapper productStockMapper;
    @Resource
    private WmsMaterialMapper materialMapper;
    @Resource
    private WmsMaterialStockMapper materialStockMapper;
    @Resource
    private WmsMaterialService materialService;
    @Resource
    private WmsStockRecordService stockRecordService;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_OUT_TYPE, subType = WMS_PROJECT_OUT_CREATE_SUB_TYPE,
            bizNo = "{{#projectOut.id}}", success = WMS_PROJECT_OUT_CREATE_SUCCESS)
    public Long createProjectOut(WmsProjectOutSaveReqVO createReqVO) {
        if (StrUtil.isBlank(createReqVO.getOutNo())) {
            createReqVO.setOutNo("PO" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4));
        }
        validateOutNoUnique(null, createReqVO.getOutNo());
        validateProject(createReqVO.getProjectId());
        validateSaveItems(createReqVO.getItems());

        WmsProjectOutDO projectOut = BeanUtils.toBean(createReqVO, WmsProjectOutDO.class);
        projectOut.setBizStatus(WmsProjectOutBizStatusEnum.DRAFT.getStatus());
        projectOut.setStatus(1);
        projectOutMapper.insert(projectOut);

        insertItems(projectOut.getId(), createReqVO.getItems());
        LogRecordContext.putVariable("projectOut", projectOut);
        return projectOut.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_OUT_TYPE, subType = WMS_PROJECT_OUT_UPDATE_SUB_TYPE,
            bizNo = "{{#updateReqVO.id}}", success = WMS_PROJECT_OUT_UPDATE_SUCCESS)
    public void updateProjectOut(WmsProjectOutSaveReqVO updateReqVO) {
        WmsProjectOutDO projectOut = validateProjectOutExists(updateReqVO.getId());
        validateDraftStatus(projectOut);
        validateProject(updateReqVO.getProjectId());
        if (StrUtil.isBlank(updateReqVO.getOutNo())) {
            updateReqVO.setOutNo(projectOut.getOutNo());
        }
        validateOutNoUnique(updateReqVO.getId(), updateReqVO.getOutNo());
        validateSaveItems(updateReqVO.getItems());

        WmsProjectOutDO updateObj = BeanUtils.toBean(updateReqVO, WmsProjectOutDO.class);
        updateObj.setBizStatus(projectOut.getBizStatus());
        projectOutMapper.updateById(updateObj);

        projectOutItemMapper.deleteByOutId(updateReqVO.getId());
        insertItems(updateReqVO.getId(), updateReqVO.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_OUT_TYPE, subType = WMS_PROJECT_OUT_DELETE_SUB_TYPE,
            bizNo = "{{#id}}", success = WMS_PROJECT_OUT_DELETE_SUCCESS)
    public void deleteProjectOut(Long id) {
        WmsProjectOutDO projectOut = validateProjectOutExists(id);
        validateDraftStatus(projectOut);

        projectOutItemMapper.deleteByOutId(id);
        projectOutMapper.deleteById(id);
        LogRecordContext.putVariable("projectOut", projectOut);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_OUT_TYPE, subType = WMS_PROJECT_OUT_SUBMIT_SUB_TYPE,
            bizNo = "{{#id}}", success = WMS_PROJECT_OUT_SUBMIT_SUCCESS)
    public void submitProjectOut(Long id) {
        WmsProjectOutDO projectOut = validateProjectOutExists(id);
        validateDraftStatus(projectOut);
        validateProject(projectOut.getProjectId());

        List<WmsProjectOutItemDO> itemList = projectOutItemMapper.selectListByOutId(id);
        validateStoredItems(itemList);

        WmsProjectOutDO updateObj = new WmsProjectOutDO();
        updateObj.setId(id);
        updateObj.setBizStatus(WmsProjectOutBizStatusEnum.PENDING.getStatus());
        updateObj.setReviewerId(null);
        updateObj.setReviewerName(null);
        updateObj.setReviewTime(null);
        updateObj.setReviewComment(null);
        projectOutMapper.updateById(updateObj);

        LogRecordContext.putVariable("projectOut", projectOut);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_OUT_TYPE, subType = WMS_PROJECT_OUT_APPROVE_SUB_TYPE,
            bizNo = "{{#reviewReqVO.id}}", success = WMS_PROJECT_OUT_APPROVE_SUCCESS)
    public void approveProjectOut(WmsProjectOutReviewReqVO reviewReqVO) {
        WmsProjectOutDO projectOut = validateProjectOutExists(reviewReqVO.getId());
        validatePendingStatus(projectOut);
        validateProject(projectOut.getProjectId());

        List<WmsProjectOutItemDO> items = projectOutItemMapper.selectListByOutId(reviewReqVO.getId());
        validateStoredItems(items);
        for (WmsProjectOutItemDO item : items) {
            WmsProjectOutItemTypeEnum itemType = WmsProjectOutItemTypeEnum.valueOfType(item.getItemType());
            if (itemType == WmsProjectOutItemTypeEnum.PRODUCT) {
                reduceUnallocatedProductStock(projectOut.getProjectId(), item.getItemId(), item.getOutQty(),
                        projectOut.getId(), projectOut.getOutNo());
            } else if (itemType == WmsProjectOutItemTypeEnum.MATERIAL) {
                materialService.reduceMaterialStock(item.getItemId(), item.getOutQty(),
                        WmsStockRecordBizTypeEnum.PROJECT_OUT.getType(), projectOut.getId(), projectOut.getOutNo());
            }
        }

        AdminUserRespDTO reviewer = getCurrentReviewer();
        WmsProjectOutDO updateObj = new WmsProjectOutDO();
        updateObj.setId(reviewReqVO.getId());
        updateObj.setBizStatus(WmsProjectOutBizStatusEnum.APPROVED.getStatus());
        updateObj.setReviewerId(reviewer != null ? reviewer.getId() : null);
        updateObj.setReviewerName(reviewer != null ? reviewer.getNickname() : null);
        updateObj.setReviewTime(LocalDateTime.now());
        updateObj.setReviewComment(StrUtil.emptyToDefault(StrUtil.trim(reviewReqVO.getReviewComment()), null));
        projectOutMapper.updateById(updateObj);

        LogRecordContext.putVariable("projectOut", projectOut);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_OUT_TYPE, subType = WMS_PROJECT_OUT_REJECT_SUB_TYPE,
            bizNo = "{{#reviewReqVO.id}}", success = WMS_PROJECT_OUT_REJECT_SUCCESS)
    public void rejectProjectOut(WmsProjectOutReviewReqVO reviewReqVO) {
        WmsProjectOutDO projectOut = validateProjectOutExists(reviewReqVO.getId());
        validatePendingStatus(projectOut);
        if (StrUtil.isBlank(reviewReqVO.getReviewComment())) {
            throw exception(PROJECT_OUT_REVIEW_COMMENT_REQUIRED);
        }

        AdminUserRespDTO reviewer = getCurrentReviewer();
        WmsProjectOutDO updateObj = new WmsProjectOutDO();
        updateObj.setId(reviewReqVO.getId());
        updateObj.setBizStatus(WmsProjectOutBizStatusEnum.REJECTED.getStatus());
        updateObj.setReviewerId(reviewer != null ? reviewer.getId() : null);
        updateObj.setReviewerName(reviewer != null ? reviewer.getNickname() : null);
        updateObj.setReviewTime(LocalDateTime.now());
        updateObj.setReviewComment(StrUtil.trim(reviewReqVO.getReviewComment()));
        projectOutMapper.updateById(updateObj);

        LogRecordContext.putVariable("projectOut", projectOut);
    }

    @Override
    public WmsProjectOutDO getProjectOut(Long id) {
        return projectOutMapper.selectById(id);
    }

    @Override
    public List<WmsProjectOutItemDO> getProjectOutItemList(Long outId) {
        return projectOutItemMapper.selectListByOutId(outId);
    }

    @Override
    public PageResult<WmsProjectOutDO> getProjectOutReviewPage(WmsProjectOutPageReqVO pageReqVO) {
        return projectOutMapper.selectReviewPage(pageReqVO);
    }

    @Override
    public PageResult<WmsProjectOutDO> getProjectOutPage(WmsProjectOutPageReqVO pageReqVO) {
        return projectOutMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<WmsProjectOutDO> getMyProjectOutDetailPage(WmsProjectOutPageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return projectOutMapper.selectMyProjectOutDetailPage(pageReqVO, userId);
    }

    @Override
    public PageResult<WmsProjectOutDO> getMyProjectOutPage(WmsProjectOutPageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return projectOutMapper.selectMyProjectOutPage(pageReqVO, userId);
    }

    @Override
    public List<WmsProjectOutDO> getProjectOutListByProjectId(Long projectId) {
        if (projectId == null) {
            return java.util.Collections.emptyList();
        }
        return projectOutMapper.selectListByProjectId(projectId);
    }

    private void insertItems(Long outId, List<WmsProjectOutItemSaveReqVO> itemVOs) {
        List<WmsProjectOutItemDO> itemList = itemVOs.stream().map(item -> {
            WmsProjectOutItemDO itemDO = BeanUtils.toBean(item, WmsProjectOutItemDO.class);
            itemDO.setId(null);
            itemDO.setOutId(outId);
            itemDO.setStatus(1);
            itemDO.setItemType(StrUtil.trim(itemDO.getItemType()));
            return itemDO;
        }).collect(Collectors.toList());
        projectOutItemMapper.insertBatch(itemList);
    }

    private void validateSaveItems(List<WmsProjectOutItemSaveReqVO> items) {
        if (CollUtil.isEmpty(items)) {
            throw exception(PROJECT_OUT_ITEM_EMPTY);
        }
        Set<String> keys = new HashSet<>();
        for (WmsProjectOutItemSaveReqVO item : items) {
            validateCommonItem(item.getItemType(), item.getItemId(), item.getOutQty(), keys);
        }
    }

    private void validateStoredItems(List<WmsProjectOutItemDO> items) {
        if (CollUtil.isEmpty(items)) {
            throw exception(PROJECT_OUT_ITEM_EMPTY);
        }
        Set<String> keys = new HashSet<>();
        for (WmsProjectOutItemDO item : items) {
            validateCommonItem(item.getItemType(), item.getItemId(), item.getOutQty(), keys);
            if (WmsProjectOutItemTypeEnum.MATERIAL.getType().equals(item.getItemType())) {
                WmsMaterialStockDO materialStock = materialStockMapper.selectByMaterialId(item.getItemId());
                BigDecimal stockQty = materialStock != null && materialStock.getStockQty() != null
                        ? materialStock.getStockQty() : BigDecimal.ZERO;
                if (stockQty.compareTo(item.getOutQty()) < 0) {
                    throw exception(PROJECT_OUT_STOCK_NOT_ENOUGH);
                }
            }
        }
    }

    private void validateCommonItem(String itemTypeValue, Long itemId, BigDecimal outQty, Set<String> keys) {
        WmsProjectOutItemTypeEnum itemType = WmsProjectOutItemTypeEnum.valueOfType(StrUtil.trim(itemTypeValue));
        if (itemType == null) {
            throw exception(PROJECT_OUT_ITEM_TYPE_INVALID);
        }
        String key = itemType.getType() + ":" + itemId;
        if (!keys.add(key)) {
            throw exception(PROJECT_OUT_ITEM_DUPLICATE);
        }
        if (outQty == null || outQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(PROJECT_OUT_STOCK_NOT_ENOUGH);
        }
        if (itemType == WmsProjectOutItemTypeEnum.PRODUCT) {
            validateProductExists(itemId);
        } else {
            WmsMaterialDO material = validateMaterialExists(itemId);
            if (!Integer.valueOf(2).equals(material.getMaterialType())) {
                throw exception(PROJECT_OUT_MATERIAL_ONLY_SUPPORT_AUXILIARY);
            }
        }
    }

    private WmsProjectOutDO validateProjectOutExists(Long id) {
        WmsProjectOutDO projectOut = projectOutMapper.selectById(id);
        if (projectOut == null) {
            throw exception(PROJECT_OUT_NOT_EXISTS);
        }
        return projectOut;
    }

    private void validateOutNoUnique(Long id, String outNo) {
        WmsProjectOutDO projectOut = projectOutMapper.selectByOutNo(outNo);
        if (projectOut == null) {
            return;
        }
        if (projectOut.getId().equals(id)) {
            return;
        }
        throw exception(PROJECT_OUT_NO_DUPLICATE);
    }

    private void validateDraftStatus(WmsProjectOutDO projectOut) {
        if (!WmsProjectOutBizStatusEnum.DRAFT.getStatus().equals(projectOut.getBizStatus())) {
            throw exception(PROJECT_OUT_STATUS_NOT_DRAFT);
        }
    }

    private void validatePendingStatus(WmsProjectOutDO projectOut) {
        if (!WmsProjectOutBizStatusEnum.PENDING.getStatus().equals(projectOut.getBizStatus())) {
            throw exception(PROJECT_OUT_STATUS_NOT_PENDING);
        }
    }

    private WmsProjectDO validateProject(Long projectId) {
        WmsProjectDO project = projectMapper.selectById(projectId);
        if (project == null) {
            throw exception(PROJECT_NOT_EXISTS);
        }
        if (!IN_PROGRESS.getValue().equals(project.getProjectStatus())) {
            throw exception(PROJECT_OUT_PROJECT_NOT_IN_PROGRESS);
        }
        return project;
    }

    private WmsProductDO validateProductExists(Long productId) {
        WmsProductDO product = productMapper.selectById(productId);
        if (product == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        return product;
    }

    private WmsMaterialDO validateMaterialExists(Long materialId) {
        WmsMaterialDO material = materialMapper.selectById(materialId);
        if (material == null) {
            throw exception(MATERIAL_NOT_EXISTS);
        }
        return material;
    }

    private void reduceUnallocatedProductStock(Long projectId, Long productId, BigDecimal outQty, Long bizId, String bizNo) {
        WmsProductDO product = validateProductExists(productId);
        WmsProductStockDO stock = productStockMapper.selectByProductIdAndProjectId(productId, projectId);
        if (stock == null || stock.getStockQty() == null || stock.getStockQty().compareTo(outQty) < 0) {
            throw exception(PROJECT_OUT_STOCK_NOT_ENOUGH);
        }

        BigDecimal beforeQty = stock.getStockQty();
        WmsProductStockDO stockUpdate = new WmsProductStockDO();
        stockUpdate.setId(stock.getId());
        stockUpdate.setStockQty(beforeQty.subtract(outQty));
        productStockMapper.updateById(stockUpdate);

        BigDecimal totalStock = product.getTotalStock() != null ? product.getTotalStock() : BigDecimal.ZERO;
        if (totalStock.compareTo(outQty) < 0) {
            throw exception(PROJECT_OUT_STOCK_NOT_ENOUGH);
        }
        WmsProductDO productUpdate = new WmsProductDO();
        productUpdate.setId(productId);
        productUpdate.setTotalStock(totalStock.subtract(outQty));
        productMapper.updateById(productUpdate);

        stockRecordService.createStockRecord(WmsStockRecordCreateReqDTO.builder()
                .itemType(WmsItemTypeEnum.PRODUCT.getType())
                .itemId(productId)
                .projectId(projectId)
                .changeQty(outQty.negate())
                .beforeQty(beforeQty)
                .bizType(WmsStockRecordBizTypeEnum.PROJECT_OUT.getType())
                .bizId(bizId)
                .bizNo(bizNo)
                .remark("项目出库:" + product.getName())
                .build());
    }

    private AdminUserRespDTO getCurrentReviewer() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return null;
        }
        return adminUserApi.getUser(userId);
    }

}

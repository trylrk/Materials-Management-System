package cn.iocoder.yudao.module.wms.service.materialcheck;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo.WmsMaterialCheckItemSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo.WmsMaterialCheckPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo.WmsMaterialCheckSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck.WmsMaterialCheckDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck.WmsMaterialCheckItemDO;
import cn.iocoder.yudao.module.wms.dal.mysql.materialcheck.WmsMaterialCheckItemMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.materialcheck.WmsMaterialCheckMapper;
import cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.wms.service.material.WmsMaterialService;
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
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;

/**
 * 材料盘点 Service 实现类
 *
 * @author Antigravity
 */
@Service
@Validated
@Slf4j
public class WmsMaterialCheckServiceImpl implements WmsMaterialCheckService {

    @Resource
    private WmsMaterialCheckMapper materialCheckMapper;
    @Resource
    private WmsMaterialCheckItemMapper materialCheckItemMapper;
    @Resource
    private WmsMaterialService materialService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_CHECK_TYPE, subType = WMS_MATERIAL_CHECK_CREATE_SUB_TYPE, bizNo = "{{#materialCheck.id}}", success = WMS_MATERIAL_CHECK_CREATE_SUCCESS)
    public Long createMaterialCheck(WmsMaterialCheckSaveReqVO createReqVO) {
        // 自动生成单号 MC + 时间戳 + 4位随机数
        if (StrUtil.isBlank(createReqVO.getCheckNo())) {
            createReqVO.setCheckNo("MC" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4));
        }

        // 校验单号唯一
        validateCheckNoUnique(null, createReqVO.getCheckNo());
        if (CollUtil.isEmpty(createReqVO.getItems())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_CHECK_ITEM_EMPTY);
        }

        // 1. 插入主表
        WmsMaterialCheckDO materialCheck = BeanUtils.toBean(createReqVO, WmsMaterialCheckDO.class);
        materialCheck.setBizStatus(0); // 默认草稿
        materialCheck.setStatus(1); // 启用
        materialCheckMapper.insert(materialCheck);

        // 2. 插入明细表
        insertItems(materialCheck.getId(), createReqVO.getItems());

        LogRecordContext.putVariable("materialCheck", materialCheck);
        return materialCheck.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_CHECK_TYPE, subType = WMS_MATERIAL_CHECK_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}", success = WMS_MATERIAL_CHECK_UPDATE_SUCCESS)
    public void updateMaterialCheck(WmsMaterialCheckSaveReqVO updateReqVO) {
        // 1. 校验存在与状态
        WmsMaterialCheckDO materialCheck = validateMaterialCheckExists(updateReqVO.getId());
        validateDraftStatus(materialCheck);
        validateCheckNoUnique(updateReqVO.getId(), updateReqVO.getCheckNo());

        if (CollUtil.isEmpty(updateReqVO.getItems())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_CHECK_ITEM_EMPTY);
        }

        // 2. 更新主表
        WmsMaterialCheckDO updateObj = BeanUtils.toBean(updateReqVO, WmsMaterialCheckDO.class);
        materialCheckMapper.updateById(updateObj);

        // 3. 先删后插更新明细
        materialCheckItemMapper.deleteByCheckId(updateReqVO.getId());
        insertItems(updateReqVO.getId(), updateReqVO.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_CHECK_TYPE, subType = WMS_MATERIAL_CHECK_DELETE_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_CHECK_DELETE_SUCCESS)
    public void deleteMaterialCheck(Long id) {
        WmsMaterialCheckDO materialCheck = validateMaterialCheckExists(id);
        validateDraftStatus(materialCheck);

        materialCheckItemMapper.deleteByCheckId(id);
        materialCheckMapper.deleteById(id);

        LogRecordContext.putVariable("materialCheck", materialCheck);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_CHECK_TYPE, subType = WMS_MATERIAL_CHECK_CONFIRM_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_CHECK_CONFIRM_SUCCESS)
    public void confirmMaterialCheck(Long id) {
        // 1. 校验存在与状态
        WmsMaterialCheckDO materialCheck = validateMaterialCheckExists(id);
        validateDraftStatus(materialCheck);

        // 2. 遍历明细，自动调整库存并记录差异
        List<WmsMaterialCheckItemDO> items = materialCheckItemMapper.selectListByCheckId(id);
        if (CollUtil.isNotEmpty(items)) {
            for (WmsMaterialCheckItemDO item : items) {
                // 计算差异：实际 - 账面
                BigDecimal actualQty = item.getActualQty() != null ? item.getActualQty() : BigDecimal.ZERO;
                BigDecimal bookQty = item.getBookQty() != null ? item.getBookQty() : BigDecimal.ZERO;
                BigDecimal delta = actualQty.subtract(bookQty);
                
                if (delta.compareTo(BigDecimal.ZERO) > 0) {
                    // 盘盈：增加库存
                    materialService.addMaterialStock(item.getMaterialId(), delta, "MATERIAL_CHECK", id, materialCheck.getCheckNo());
                } else if (delta.compareTo(BigDecimal.ZERO) < 0) {
                    // 盘亏：扣减库存
                    materialService.reduceMaterialStock(item.getMaterialId(), delta.abs(), "MATERIAL_CHECK", id, materialCheck.getCheckNo());
                }
                
                // 更新差异数量到明细记录中
                WmsMaterialCheckItemDO updateItem = new WmsMaterialCheckItemDO();
                updateItem.setId(item.getId());
                updateItem.setDeltaQty(delta);
                materialCheckItemMapper.updateById(updateItem);
            }
        }

        // 3. 更新单据状态为已确认
        materialCheckMapper.updateConfirmStatus(id, 1, LocalDateTime.now());

        LogRecordContext.putVariable("materialCheck", materialCheck);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_CHECK_TYPE, subType = WMS_MATERIAL_CHECK_CANCEL_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_CHECK_CANCEL_SUCCESS)
    public void cancelMaterialCheck(Long id) {
        WmsMaterialCheckDO materialCheck = validateMaterialCheckExists(id);
        if (materialCheck.getBizStatus() != 1) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_CHECK_STATUS_NOT_CONFIRM);
        }

        // 盘点作废通常不回滚库存（因为实际库存已发生变化），仅标记单据无效。
        WmsMaterialCheckDO updateObj = new WmsMaterialCheckDO();
        updateObj.setId(id);
        updateObj.setBizStatus(2); // 已作废
        updateObj.setCancelTime(LocalDateTime.now());
        materialCheckMapper.updateById(updateObj);

        LogRecordContext.putVariable("materialCheck", materialCheck);
    }

    @Override
    public WmsMaterialCheckDO getMaterialCheck(Long id) {
        return materialCheckMapper.selectById(id);
    }

    @Override
    public List<WmsMaterialCheckItemDO> getMaterialCheckItemList(Long checkId) {
        return materialCheckItemMapper.selectListByCheckId(checkId);
    }

    @Override
    public PageResult<WmsMaterialCheckDO> getMaterialCheckPage(WmsMaterialCheckPageReqVO pageReqVO) {
        return materialCheckMapper.selectPage(pageReqVO);
    }

    private void insertItems(Long checkId, List<WmsMaterialCheckItemSaveReqVO> itemVOs) {
        List<WmsMaterialCheckItemDO> itemList = itemVOs.stream().map(item -> {
            WmsMaterialCheckItemDO itemDO = BeanUtils.toBean(item, WmsMaterialCheckItemDO.class);
            itemDO.setId(null);
            itemDO.setCheckId(checkId);
            itemDO.setStatus(1);
            // 计算差异数量：实际 - 账面
            BigDecimal actualQty = item.getActualQty() != null ? item.getActualQty() : BigDecimal.ZERO;
            BigDecimal bookQty = item.getBookQty() != null ? item.getBookQty() : BigDecimal.ZERO;
            itemDO.setDeltaQty(actualQty.subtract(bookQty));
            return itemDO;
        }).collect(Collectors.toList());
        materialCheckItemMapper.insertBatch(itemList);
    }

    private WmsMaterialCheckDO validateMaterialCheckExists(Long id) {
        WmsMaterialCheckDO materialCheck = materialCheckMapper.selectById(id);
        if (materialCheck == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_CHECK_NOT_EXISTS);
        }
        return materialCheck;
    }

    private void validateCheckNoUnique(Long id, String checkNo) {
        WmsMaterialCheckDO materialCheck = materialCheckMapper.selectByCheckNo(checkNo);
        if (materialCheck == null) {
            return;
        }
        if (materialCheck.getId().equals(id)) {
            return;
        }
        throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_CHECK_NO_DUPLICATE);
    }

    private void validateDraftStatus(WmsMaterialCheckDO materialCheck) {
        if (materialCheck.getBizStatus() != 0) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_CHECK_STATUS_NOT_DRAFT);
        }
    }
}

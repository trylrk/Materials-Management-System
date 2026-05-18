package cn.iocoder.yudao.module.wms.service.materialout;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.wms.controller.admin.materialout.vo.MaterialOutItemSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialout.vo.MaterialOutPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialout.vo.MaterialOutSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialout.WmsMaterialOutDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialout.WmsMaterialOutItemDO;
import cn.iocoder.yudao.module.wms.dal.mysql.materialout.WmsMaterialOutItemMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.materialout.WmsMaterialOutMapper;
import cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.*;
import cn.iocoder.yudao.module.wms.service.material.WmsMaterialService;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;

/**
 * 材料出库 Service 实现类
 *
 * @author Antigravity
 */
@Service
@Validated
@Slf4j
public class WmsMaterialOutServiceImpl implements WmsMaterialOutService {

    @Resource
    private WmsMaterialOutMapper materialOutMapper;
    @Resource
    private WmsMaterialOutItemMapper materialOutItemMapper;
    @Resource
    private WmsMaterialService materialService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_OUT_TYPE, subType = WMS_MATERIAL_OUT_CREATE_SUB_TYPE, bizNo = "{{#materialOut.id}}", success = WMS_MATERIAL_OUT_CREATE_SUCCESS)
    public Long createMaterialOut(MaterialOutSaveReqVO createReqVO) {
        // 自动生成单号 MO + 时间戳 + 4位随机数
        if (StrUtil.isBlank(createReqVO.getOutNo())) {
            createReqVO.setOutNo("MO" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4));
        }

        // 校验单号唯一
        validateOutNoUnique(null, createReqVO.getOutNo());
        if (CollUtil.isEmpty(createReqVO.getItems())) {
            throw ServiceExceptionUtil.exception(MATERIAL_OUT_ITEM_EMPTY);
        }

        // 2. 插入主表
        WmsMaterialOutDO materialOut = BeanUtils.toBean(createReqVO, WmsMaterialOutDO.class);
        materialOut.setBizStatus(0); // 默认草稿
        materialOut.setStatus(1); // 启用
        materialOutMapper.insert(materialOut);

        // 3. 插入明细表
        insertItems(materialOut.getId(), createReqVO.getItems());

        LogRecordContext.putVariable("materialOut", materialOut);
        return materialOut.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_OUT_TYPE, subType = WMS_MATERIAL_OUT_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}", success = WMS_MATERIAL_OUT_UPDATE_SUCCESS)
    public void updateMaterialOut(MaterialOutSaveReqVO updateReqVO) {
        // 1. 校验存在与状态
        WmsMaterialOutDO materialOut = validateMaterialOutExists(updateReqVO.getId());
        validateDraftStatus(materialOut);
        validateOutNoUnique(updateReqVO.getId(), updateReqVO.getOutNo());

        if (CollUtil.isEmpty(updateReqVO.getItems())) {
            throw ServiceExceptionUtil.exception(MATERIAL_OUT_ITEM_EMPTY);
        }

        // 2. 更新主表
        WmsMaterialOutDO updateObj = BeanUtils.toBean(updateReqVO, WmsMaterialOutDO.class);
        materialOutMapper.updateById(updateObj);

        // 3. 先删后插更新明细
        materialOutItemMapper.deleteByOutId(updateReqVO.getId());
        insertItems(updateReqVO.getId(), updateReqVO.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_OUT_TYPE, subType = WMS_MATERIAL_OUT_DELETE_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_OUT_DELETE_SUCCESS)
    public void deleteMaterialOut(Long id) {
        WmsMaterialOutDO materialOut = validateMaterialOutExists(id);
        validateDraftStatus(materialOut);

        materialOutItemMapper.deleteByOutId(id);
        materialOutMapper.deleteById(id);

        LogRecordContext.putVariable("materialOut", materialOut);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_OUT_TYPE, subType = WMS_MATERIAL_OUT_CONFIRM_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_OUT_CONFIRM_SUCCESS)
    public void confirmMaterialOut(Long id) {
        // 1. 校验存在与状态
        WmsMaterialOutDO materialOut = validateMaterialOutExists(id);
        validateDraftStatus(materialOut);

        // 2. 扣除库存，并记录流水
        List<WmsMaterialOutItemDO> items = materialOutItemMapper.selectListByOutId(id);
        if (CollUtil.isNotEmpty(items)) {
            for (WmsMaterialOutItemDO item : items) {
                // 扣减库存逻辑
                materialService.reduceMaterialStock(
                        item.getMaterialId(),
                        item.getOutQty(),
                        "MATERIAL_OUT",
                        id,
                        materialOut.getOutNo()
                );
            }
        }

        // 3. 更新状态为已确认
        materialOutMapper.updateConfirmStatus(id, 1, LocalDateTime.now());

        LogRecordContext.putVariable("materialOut", materialOut);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_OUT_TYPE, subType = WMS_MATERIAL_OUT_CANCEL_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_OUT_CANCEL_SUCCESS)
    public void cancelMaterialOut(Long id) {
        WmsMaterialOutDO materialOut = validateMaterialOutExists(id);
        if (materialOut.getBizStatus() != 1) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_OUT_STATUS_NOT_CONFIRM);
        }

        // 冲回库存
        List<WmsMaterialOutItemDO> items = materialOutItemMapper.selectListByOutId(id);
        if (CollUtil.isNotEmpty(items)) {
            for (WmsMaterialOutItemDO item : items) {
                materialService.addMaterialStock(
                        item.getMaterialId(),
                        item.getOutQty(),
                        "MATERIAL_OUT_CANCEL",
                        id,
                        materialOut.getOutNo()
                );
            }
        }

        // 更新状态为已作废
        WmsMaterialOutDO updateObj = new WmsMaterialOutDO();
        updateObj.setId(id);
        updateObj.setBizStatus(2);
        updateObj.setCancelTime(LocalDateTime.now());
        materialOutMapper.updateById(updateObj);

        LogRecordContext.putVariable("materialOut", materialOut);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteMaterialOut(List<Long> ids) {
        ids.forEach(this::deleteMaterialOut);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchConfirmMaterialOut(List<Long> ids) {
        ids.forEach(this::confirmMaterialOut);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCancelMaterialOut(List<Long> ids) {
        ids.forEach(this::cancelMaterialOut);
    }

    @Override
    public WmsMaterialOutDO getMaterialOut(Long id) {
        return materialOutMapper.selectById(id);
    }

    @Override
    public List<WmsMaterialOutItemDO> getMaterialOutItemList(Long outId) {
        return materialOutItemMapper.selectListByOutId(outId);
    }

    @Override
    public PageResult<WmsMaterialOutDO> getMaterialOutPage(MaterialOutPageReqVO pageReqVO) {
        return materialOutMapper.selectPage(pageReqVO);
    }

    private void insertItems(Long outId, List<MaterialOutItemSaveReqVO> itemVOs) {
        List<WmsMaterialOutItemDO> itemList = itemVOs.stream().map(item -> {
            WmsMaterialOutItemDO itemDO = BeanUtils.toBean(item, WmsMaterialOutItemDO.class);
            itemDO.setId(null);
            itemDO.setOutId(outId);
            itemDO.setStatus(1);
            return itemDO;
        }).collect(Collectors.toList());
        materialOutItemMapper.insertBatch(itemList);
    }

    private WmsMaterialOutDO validateMaterialOutExists(Long id) {
        WmsMaterialOutDO materialOut = materialOutMapper.selectById(id);
        if (materialOut == null) {
            throw ServiceExceptionUtil.exception(MATERIAL_OUT_NOT_EXISTS);
        }
        return materialOut;
    }

    private void validateOutNoUnique(Long id, String outNo) {
        WmsMaterialOutDO materialOut = materialOutMapper.selectByOutNo(outNo);
        if (materialOut == null) {
            return;
        }
        if (materialOut.getId().equals(id)) {
            return;
        }
        throw ServiceExceptionUtil.exception(MATERIAL_OUT_NO_DUPLICATE);
    }

    private void validateDraftStatus(WmsMaterialOutDO materialOut) {
        if (materialOut.getBizStatus() != 0) {
            throw ServiceExceptionUtil.exception(MATERIAL_OUT_STATUS_NOT_DRAFT);
        }
    }

}

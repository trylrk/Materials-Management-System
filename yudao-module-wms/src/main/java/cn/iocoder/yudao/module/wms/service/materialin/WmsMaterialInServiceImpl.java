package cn.iocoder.yudao.module.wms.service.materialin;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.wms.controller.admin.materialin.vo.MaterialInItemSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialin.vo.MaterialInPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialin.vo.MaterialInSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialin.WmsMaterialInDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialin.WmsMaterialInItemDO;
import cn.iocoder.yudao.module.wms.dal.mysql.materialin.WmsMaterialInItemMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.materialin.WmsMaterialInMapper;
import cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.wms.service.material.WmsMaterialService;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;

/**
 * 材料入库 Service 实现类
 *
 * @author Antigravity
 */
@Service
@Validated
@Slf4j
public class WmsMaterialInServiceImpl implements WmsMaterialInService {

    @Resource
    private WmsMaterialInMapper materialInMapper;
    @Resource
    private WmsMaterialInItemMapper materialInItemMapper;
    @Resource
    private WmsMaterialService materialService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_IN_TYPE, subType = WMS_MATERIAL_IN_CREATE_SUB_TYPE, bizNo = "{{#materialIn.id}}", success = WMS_MATERIAL_IN_CREATE_SUCCESS)
    public Long createMaterialIn(MaterialInSaveReqVO createReqVO) {
        // 如果未填入单号，则自动生成单号 IN-时间戳-4位随机数
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getInNo())) {
            createReqVO.setInNo("MI" + cn.hutool.core.date.DateUtil.format(new java.util.Date(), "yyyyMMddHHmmss") + cn.hutool.core.util.RandomUtil.randomNumbers(4));
        }
        
        // 校验入库单号是否重复
        validateInNoUnique(null, createReqVO.getInNo());
        if (CollUtil.isEmpty(createReqVO.getItems())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_IN_ITEM_EMPTY);
        }

        // 2. 插入主表
        WmsMaterialInDO materialIn = BeanUtils.toBean(createReqVO, WmsMaterialInDO.class);
        materialIn.setBizStatus(0); // 默认草稿
        materialIn.setStatus(1); // 启用
        materialInMapper.insert(materialIn);

        // 3. 插入明细表
        insertItems(materialIn.getId(), createReqVO.getItems());

        LogRecordContext.putVariable("materialIn", materialIn);
        return materialIn.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_IN_TYPE, subType = WMS_MATERIAL_IN_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}", success = WMS_MATERIAL_IN_UPDATE_SUCCESS)
    public void updateMaterialIn(MaterialInSaveReqVO updateReqVO) {
        // 1. 校验存在
        WmsMaterialInDO materialIn = validateMaterialInExists(updateReqVO.getId());
        validateDraftStatus(materialIn);
        validateInNoUnique(updateReqVO.getId(), updateReqVO.getInNo());

        if (CollUtil.isEmpty(updateReqVO.getItems())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_IN_ITEM_EMPTY);
        }

        // 2. 更新主表
        WmsMaterialInDO updateObj = BeanUtils.toBean(updateReqVO, WmsMaterialInDO.class);
        materialInMapper.updateById(updateObj);

        // 3. 先删后插更新明细
        materialInItemMapper.deleteByInId(updateReqVO.getId());
        insertItems(updateReqVO.getId(), updateReqVO.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_IN_TYPE, subType = WMS_MATERIAL_IN_DELETE_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_IN_DELETE_SUCCESS)
    public void deleteMaterialIn(Long id) {
        // 校验存在与草稿状态
        WmsMaterialInDO materialIn = validateMaterialInExists(id);
        validateDraftStatus(materialIn);

        materialInItemMapper.deleteByInId(id);
        materialInMapper.deleteById(id);

        LogRecordContext.putVariable("materialIn", materialIn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_IN_TYPE, subType = WMS_MATERIAL_IN_CONFIRM_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_IN_CONFIRM_SUCCESS)
    public void confirmMaterialIn(Long id) {
        // 1. 校验存在与草稿状态
        WmsMaterialInDO materialIn = validateMaterialInExists(id);
        validateDraftStatus(materialIn);

        // 2. 更新状态为已确认（只更新 bizStatus 和 confirmTime 字段）
        materialInMapper.updateConfirmStatus(id, 1, LocalDateTime.now());

        // 3. 增加库存，并记录流水
        List<WmsMaterialInItemDO> items = materialInItemMapper.selectListByInId(id);
        if (items != null && !items.isEmpty()) {
            for (WmsMaterialInItemDO item : items) {
                // 添加空值检查
                if (item != null && item.getMaterialId() != null && item.getInQty() != null) {
                    materialService.addMaterialStock(
                            item.getMaterialId(),
                            item.getInQty(),
                            "MATERIAL_IN",
                            id,
                            materialIn.getInNo()
                    );
                }
            }
        }

        LogRecordContext.putVariable("materialIn", materialIn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_IN_TYPE, subType = WMS_MATERIAL_IN_CANCEL_SUB_TYPE, bizNo = "{{#id}}", success = WMS_MATERIAL_IN_CANCEL_SUCCESS)
    public void cancelMaterialIn(Long id) {
        WmsMaterialInDO materialIn = validateMaterialInExists(id);
        if (materialIn.getBizStatus() != 1) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_IN_STATUS_NOT_CONFIRM);
        }

        // 扣除库存，并记录流水冲销
        List<WmsMaterialInItemDO> items = materialInItemMapper.selectListByInId(id);
        for (WmsMaterialInItemDO item : items) {
            materialService.reduceMaterialStock(item.getMaterialId(), item.getInQty(), "MATERIAL_IN_CANCEL", id, materialIn.getInNo());
        }

        // 更新状态为已作废
        WmsMaterialInDO updateObj = new WmsMaterialInDO();
        updateObj.setId(id);
        updateObj.setBizStatus(2);
        updateObj.setCancelTime(LocalDateTime.now());
        materialInMapper.updateById(updateObj);

        LogRecordContext.putVariable("materialIn", materialIn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteMaterialIn(List<Long> ids) {
        ids.forEach(this::deleteMaterialIn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchConfirmMaterialIn(List<Long> ids) {
        ids.forEach(this::confirmMaterialIn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCancelMaterialIn(List<Long> ids) {
        ids.forEach(this::cancelMaterialIn);
    }

    @Override
    public WmsMaterialInDO getMaterialIn(Long id) {
        return materialInMapper.selectById(id);
    }

    @Override
    public List<WmsMaterialInItemDO> getMaterialInItemList(Long inId) {
        return materialInItemMapper.selectListByInId(inId);
    }

    @Override
    public PageResult<WmsMaterialInDO> getMaterialInPage(MaterialInPageReqVO pageReqVO) {
        return materialInMapper.selectPage(pageReqVO);
    }

    private void insertItems(Long inId, List<MaterialInItemSaveReqVO> itemVOs) {
        List<WmsMaterialInItemDO> itemList = itemVOs.stream().map(item -> {
            WmsMaterialInItemDO itemDO = BeanUtils.toBean(item, WmsMaterialInItemDO.class);
            itemDO.setId(null);
            itemDO.setInId(inId);
            itemDO.setStatus(1);
            return itemDO;
        }).collect(Collectors.toList());
        materialInItemMapper.insertBatch(itemList);
    }

    private WmsMaterialInDO validateMaterialInExists(Long id) {
        WmsMaterialInDO materialIn = materialInMapper.selectById(id);
        if (materialIn == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_IN_NOT_EXISTS);
        }
        return materialIn;
    }

    private void validateInNoUnique(Long id, String inNo) {
        WmsMaterialInDO materialIn = materialInMapper.selectByInNo(inNo);
        if (materialIn == null) {
            return;
        }
        // 如果是更新，允许自己的名字相同
        if (materialIn.getId().equals(id)) {
            return;
        }
        throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_IN_NO_DUPLICATE);
    }

    private void validateDraftStatus(WmsMaterialInDO materialIn) {
        if (materialIn.getBizStatus() != 0) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.MATERIAL_IN_STATUS_NOT_DRAFT);
        }
    }
}

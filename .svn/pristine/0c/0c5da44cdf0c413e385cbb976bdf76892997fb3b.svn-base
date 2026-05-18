package cn.iocoder.yudao.module.wms.service.material;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.*;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialStockDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialStockMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import cn.iocoder.yudao.module.wms.service.stockrecord.WmsStockRecordService;
import cn.iocoder.yudao.module.wms.service.stockrecord.dto.WmsStockRecordCreateReqDTO;
import cn.iocoder.yudao.module.wms.enums.WmsItemTypeEnum;
import cn.iocoder.yudao.module.wms.enums.stockrecord.WmsStockRecordBizTypeEnum;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;

/**
 * 材料 Service 实现
 */
@Service
public class WmsMaterialServiceImpl implements WmsMaterialService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private WmsMaterialMapper materialMapper;

    @Resource
    private WmsMaterialStockMapper materialStockMapper;

    @Resource
    private WmsStockRecordService stockRecordService;

    @Resource
    private WmsUnitMapper unitMapper;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_TYPE, subType = WMS_MATERIAL_CREATE_SUB_TYPE, bizNo = "{{#_ret}}",
            success = WMS_MATERIAL_CREATE_SUCCESS)
    public Long createMaterial(WmsMaterialSaveReqVO createReqVO) {
        String materialName = normalizeMaterialName(createReqVO.getName());
        String spec1 = normalizeSpecValue(createReqVO.getSpec1());
        String spec2 = normalizeSpecValue(createReqVO.getSpec2());
        String spec3 = normalizeSpecValue(createReqVO.getSpec3());
        // 校验名称唯一
        validateMaterialUnique(null, materialName, spec1, spec2, spec3);
        // 校验单位存在
        validateUnitExists(createReqVO.getUnitId());

        // 新增材料
        WmsMaterialDO material = new WmsMaterialDO();
        material.setName(materialName);
        material.setMaterialType(createReqVO.getMaterialType());
        material.setSpec1(spec1);
        material.setSpec2(spec2);
        material.setSpec3(spec3);
        material.setUnitId(createReqVO.getUnitId());
        material.setImageUrl(createReqVO.getImageUrl());
        material.setRemark(createReqVO.getRemark());
        material.setStatus(1);
        materialMapper.insert(material);

        // 初始化材料库存
        BigDecimal initialStockQty = createReqVO.getStockQty() != null ? createReqVO.getStockQty() : BigDecimal.ZERO;
        WmsMaterialStockDO stock = new WmsMaterialStockDO();
        stock.setMaterialId(material.getId());
        stock.setStockQty(initialStockQty);
        stock.setStatus(1);
        materialStockMapper.insert(stock);

        // 如果初始库存大于0，需要记录库存台账
        if (initialStockQty.compareTo(BigDecimal.ZERO) > 0) {
            stockRecordService.createStockRecord(WmsStockRecordCreateReqDTO.builder()
                    .itemType(WmsItemTypeEnum.MATERIAL.getType())
                    .itemId(material.getId())
                    .changeQty(initialStockQty)
                    .beforeQty(BigDecimal.ZERO)
                    .bizType(WmsStockRecordBizTypeEnum.MATERIAL_INITIAL.getType())
                    .bizId(material.getId())
                    .bizNo("") // 初始库存无业务单号
                    .build());
        }

        LogRecordContext.putVariable("material", material);
        return material.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_TYPE, subType = WMS_MATERIAL_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = WMS_MATERIAL_UPDATE_SUCCESS)
    public void updateMaterial(WmsMaterialSaveReqVO updateReqVO) {
        WmsMaterialDO material = validateMaterialExists(updateReqVO.getId());
        String materialName = normalizeMaterialName(updateReqVO.getName());
        String spec1 = normalizeSpecValue(updateReqVO.getSpec1());
        String spec2 = normalizeSpecValue(updateReqVO.getSpec2());
        String spec3 = normalizeSpecValue(updateReqVO.getSpec3());
        // 校验名称唯一
        validateMaterialUnique(updateReqVO.getId(), materialName, spec1, spec2, spec3);
        // 校验单位存在
        if (updateReqVO.getUnitId() != null) {
            validateUnitExists(updateReqVO.getUnitId());
        }

        // 更新材料
        WmsMaterialDO updateObj = new WmsMaterialDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setName(materialName);
        updateObj.setMaterialType(updateReqVO.getMaterialType());
        updateObj.setSpec1(spec1);
        updateObj.setSpec2(spec2);
        updateObj.setSpec3(spec3);
        updateObj.setUnitId(updateReqVO.getUnitId());
        updateObj.setImageUrl(updateReqVO.getImageUrl());
        updateObj.setRemark(updateReqVO.getRemark());
        materialMapper.updateById(updateObj);

        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(material, WmsMaterialSaveReqVO.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_TYPE, subType = WMS_MATERIAL_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_MATERIAL_DELETE_SUCCESS)
    public void deleteMaterial(Long id) {
        WmsMaterialDO material = validateMaterialExists(id);

        // 校验库存是否为0
        WmsMaterialStockDO stock = materialStockMapper.selectByMaterialId(id);
        if (stock != null && stock.getStockQty() != null && stock.getStockQty().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(MATERIAL_STOCK_NOT_EMPTY);
        }

        // TODO: 校验是否被产品BOM引用、已确认的出入库/盘点单据引用

        // 软删除材料及库存
        materialMapper.deleteById(id);
        if (stock != null) {
            materialStockMapper.deleteById(stock.getId());
        }

        LogRecordContext.putVariable("material", material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_TYPE, subType = WMS_MATERIAL_DELETE_SUB_TYPE, bizNo = "0",
            success = WMS_MATERIAL_BATCH_DELETE_SUCCESS)
    public void batchDeleteMaterial(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            deleteMaterial(id);
        }
    }

    @Override
    public WmsMaterialRespVO getMaterial(Long id) {
        WmsMaterialDO material = materialMapper.selectById(id);
        if (material == null) {
            return null;
        }
        return convertToRespVO(material);
    }

    @Override
    public PageResult<WmsMaterialRespVO> getMaterialPage(WmsMaterialPageReqVO pageReqVO) {
        PageResult<WmsMaterialDO> pageResult = materialMapper.selectPage(pageReqVO);
        List<WmsMaterialRespVO> voList = pageResult.getList().stream()
                .map(this::convertToRespVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public List<WmsMaterialSimpleRespVO> getMaterialSimpleList() {
        List<WmsMaterialDO> list = materialMapper.selectListByStatus(1);
        return list.stream()
                .map(material -> {
                    WmsMaterialSimpleRespVO vo = new WmsMaterialSimpleRespVO();
                    vo.setId(material.getId());
                    vo.setName(material.getName());
                    vo.setMaterialType(material.getMaterialType());
                    vo.setSpec1(material.getSpec1());
                    vo.setSpec2(material.getSpec2());
                    vo.setSpec3(material.getSpec3());
                    vo.setUnitId(material.getUnitId());
                    // 填充单位名称
                    if (material.getUnitId() != null) {
                        WmsUnitDO unit = unitMapper.selectById(material.getUnitId());
                        if (unit != null) {
                            vo.setUnitName(unit.getName());
                        }
                    }
                    // 填充库存数量
                    WmsMaterialStockDO stock = materialStockMapper.selectByMaterialId(material.getId());
                    vo.setStockQty(stock != null && stock.getStockQty() != null ? stock.getStockQty() : java.math.BigDecimal.ZERO);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public WmsMaterialImportRespVO importMaterialList(List<WmsMaterialImportExcelVO> importMaterials, Boolean updateSupport) {
        List<WmsMaterialImportExcelVO> materials = importMaterials == null ? new ArrayList<>() : importMaterials.stream()
                .filter(item -> StrUtil.isNotBlank(item.getName()))
                .collect(Collectors.toList());
        WmsMaterialImportRespVO respVO = WmsMaterialImportRespVO.builder()
                .createMaterialNames(new ArrayList<>())
                .updateMaterialNames(new ArrayList<>())
                .failureMaterialNames(new LinkedHashMap<>())
                .build();
        boolean canUpdate = Boolean.TRUE.equals(updateSupport);
        materials.forEach(item -> {
            String materialName = StrUtil.blankToDefault(item.getName(), "未命名材料");
            try {
                transactionTemplate.executeWithoutResult(status -> doImportMaterial(item, canUpdate, respVO));
            } catch (Exception ex) {
                respVO.getFailureMaterialNames().put(materialName, ExceptionUtil.getRootCauseMessage(ex));
            }
        });
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_TYPE, subType = WMS_MATERIAL_STATUS_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_MATERIAL_STATUS_SUCCESS)
    public void updateMaterialStatus(Long id, Integer status) {
        WmsMaterialDO material = validateMaterialExists(id);
        WmsMaterialDO updateObj = new WmsMaterialDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        materialMapper.updateById(updateObj);

        LogRecordContext.putVariable("material", material);
        LogRecordContext.putVariable("status", status == 1 ? "启用" : "禁用");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_MATERIAL_TYPE, subType = WMS_MATERIAL_STATUS_SUB_TYPE, bizNo = "0",
            success = WMS_MATERIAL_BATCH_STATUS_SUCCESS)
    public void batchUpdateMaterialStatus(List<Long> ids, Integer status) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            updateMaterialStatus(id, status);
        }
    }

    // ==================== 私有方法 ====================

    private WmsMaterialDO validateMaterialExists(Long id) {
        WmsMaterialDO material = materialMapper.selectById(id);
        if (material == null) {
            throw exception(MATERIAL_NOT_EXISTS);
        }
        return material;
    }

    private void validateMaterialUnique(Long id, String name, String spec1, String spec2, String spec3) {
        if (StrUtil.isBlank(name)) {
            return;
        }
        List<WmsMaterialDO> materials = materialMapper.selectListByName(name);
        for (WmsMaterialDO material : materials) {
            if (id != null && material.getId().equals(id)) {
                continue;
            }
            if (isSameMaterialIdentity(material, name, spec1, spec2, spec3)) {
                throw exception(MATERIAL_NAME_DUPLICATE);
            }
        }
    }

    private void validateUnitExists(Long unitId) {
        if (unitId == null) {
            return;
        }
        WmsUnitDO unit = unitMapper.selectById(unitId);
        if (unit == null) {
            throw exception(MATERIAL_UNIT_NOT_EXISTS);
        }
    }

    /**
     * 将DO转换为RespVO，填充单位名称、库存数量、类型名称
     */
    private void doImportMaterial(WmsMaterialImportExcelVO importMaterial, boolean updateSupport,
                                  WmsMaterialImportRespVO respVO) {
        WmsMaterialSaveReqVO saveReqVO = buildImportSaveReqVO(importMaterial);
        WmsMaterialDO existMaterial = findMaterialByNameAndSpecs(
                saveReqVO.getName(), saveReqVO.getSpec1(), saveReqVO.getSpec2(), saveReqVO.getSpec3());
        if (existMaterial == null) {
            createMaterial(saveReqVO);
            respVO.getCreateMaterialNames().add(saveReqVO.getName());
            return;
        }
        if (!updateSupport) {
            throw new IllegalArgumentException("材料名称已存在，无法导入");
        }
        saveReqVO.setId(existMaterial.getId());
        saveReqVO.setStockQty(null); // 已存在材料仅更新基础信息，不更新库存
        updateMaterial(saveReqVO);
        syncImportMaterialStock(existMaterial.getId(),
                importMaterial.getStockQty() == null ? BigDecimal.ZERO : importMaterial.getStockQty());
        respVO.getUpdateMaterialNames().add(saveReqVO.getName());
    }

    private void syncImportMaterialStock(Long materialId, BigDecimal targetQty) {
        BigDecimal finalTargetQty = targetQty != null ? targetQty : BigDecimal.ZERO;
        WmsMaterialStockDO stockDO = materialStockMapper.selectByMaterialId(materialId);
        BigDecimal currentQty = stockDO != null && stockDO.getStockQty() != null ? stockDO.getStockQty() : BigDecimal.ZERO;
        int compareResult = finalTargetQty.compareTo(currentQty);
        if (compareResult == 0) {
            return;
        }
        if (compareResult > 0) {
            addMaterialStock(materialId, finalTargetQty.subtract(currentQty),
                    WmsStockRecordBizTypeEnum.MATERIAL_INITIAL.getType(), materialId, "IMPORT");
            return;
        }
        reduceMaterialStock(materialId, currentQty.subtract(finalTargetQty),
                WmsStockRecordBizTypeEnum.MATERIAL_INITIAL.getType(), materialId, "IMPORT");
    }

    private WmsMaterialSaveReqVO buildImportSaveReqVO(WmsMaterialImportExcelVO importMaterial) {
        WmsMaterialSaveReqVO saveReqVO = new WmsMaterialSaveReqVO();
        saveReqVO.setName(normalizeMaterialName(importMaterial.getName()));
        saveReqVO.setMaterialType(parseMaterialType(importMaterial.getMaterialType()));
        saveReqVO.setSpec1(normalizeSpecValue(importMaterial.getSpec1()));
        saveReqVO.setSpec2(normalizeSpecValue(importMaterial.getSpec2()));
        saveReqVO.setSpec3(normalizeSpecValue(importMaterial.getSpec3()));
        saveReqVO.setUnitId(parseUnitId(importMaterial.getUnitName()));
        saveReqVO.setRemark(StrUtil.emptyToDefault(StrUtil.trim(importMaterial.getRemark()), null));
        BigDecimal stockQty = importMaterial.getStockQty() == null ? BigDecimal.ZERO : importMaterial.getStockQty();
        if (stockQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("初始库存不能小于 0");
        }
        saveReqVO.setStockQty(stockQty);
        return saveReqVO;
    }

    private Integer parseMaterialType(String materialType) {
        String value = StrUtil.trim(materialType);
        if ( "主材".equals(value) ) {
            return 1;
        }
        if ("辅材".equals(value) ) {
            return 2;
        }
        throw new IllegalArgumentException("材料类型仅支持 主材辅材");
    }

    private Long parseUnitId(String unitName) {
        String value = StrUtil.trim(unitName);
        if (StrUtil.isBlank(value)) {
            throw new IllegalArgumentException("单位名称不能为空");
        }
        WmsUnitDO unit = unitMapper.selectByName(value);
        if (unit == null) {
            unit = unitMapper.selectByShortName(value);
        }
        if (unit == null) {
            throw new IllegalArgumentException("单位不存在: " + value);
        }
        return unit.getId();
    }

    private WmsMaterialDO findMaterialByNameAndSpecs(String name, String spec1, String spec2, String spec3) {
        List<WmsMaterialDO> materials = materialMapper.selectListByName(name);
        return materials.stream()
                .filter(material -> isSameMaterialIdentity(material, name, spec1, spec2, spec3))
                .findFirst()
                .orElse(null);
    }

    private boolean isSameMaterialIdentity(WmsMaterialDO material, String name, String spec1, String spec2, String spec3) {
        return StrUtil.equals(normalizeMaterialName(material.getName()), normalizeMaterialName(name))
                && StrUtil.equals(normalizeSpecValue(material.getSpec1()), normalizeSpecValue(spec1))
                && StrUtil.equals(normalizeSpecValue(material.getSpec2()), normalizeSpecValue(spec2))
                && StrUtil.equals(normalizeSpecValue(material.getSpec3()), normalizeSpecValue(spec3));
    }

    private String normalizeMaterialName(String name) {
        return StrUtil.trim(name);
    }

    private String normalizeSpecValue(String spec) {
        return StrUtil.emptyToDefault(StrUtil.trim(spec), null);
    }

    private WmsMaterialRespVO convertToRespVO(WmsMaterialDO material) {
        WmsMaterialRespVO respVO = BeanUtils.toBean(material, WmsMaterialRespVO.class);

        // 填充单位名称
        WmsUnitDO unit = unitMapper.selectById(material.getUnitId());
        if (unit != null) {
            respVO.setUnitName(unit.getName());
        }

        // 填充库存数量
        WmsMaterialStockDO stock = materialStockMapper.selectByMaterialId(material.getId());
        respVO.setStockQty(stock != null && stock.getStockQty() != null ? stock.getStockQty() : BigDecimal.ZERO);

        // 填充类型名称
        if (material.getMaterialType() != null) {
            respVO.setMaterialTypeName(material.getMaterialType() == 1 ? "主材" : "辅材");
        }

        // 格式化时间
        if (respVO.getCreateTime() != null) {
            respVO.setCreateTimeStr(respVO.getCreateTime().format(DATE_TIME_FORMATTER));
        }
        if (respVO.getUpdateTime() != null) {
            respVO.setUpdateTimeStr(respVO.getUpdateTime().format(DATE_TIME_FORMATTER));
        }

        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMaterialStock(Long materialId, BigDecimal qty, String bizType, Long bizId, String bizNo) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        WmsMaterialStockDO stockDO = materialStockMapper.selectByMaterialId(materialId);
        BigDecimal beforeQty = BigDecimal.ZERO;

        if (stockDO == null) {
            stockDO = new WmsMaterialStockDO();
            stockDO.setMaterialId(materialId);
            stockDO.setStockQty(qty);
            stockDO.setStatus(1);
            materialStockMapper.insert(stockDO);
        } else {
            beforeQty = stockDO.getStockQty() != null ? stockDO.getStockQty() : BigDecimal.ZERO;
            materialStockMapper.increaseStockQty(stockDO.getId(), qty);
        }

        // 记录 zn_wms_stock_record
        stockRecordService.createStockRecord(WmsStockRecordCreateReqDTO.builder()
                .itemType(WmsItemTypeEnum.MATERIAL.getType())
                .itemId(materialId)
                .changeQty(qty)
                .beforeQty(beforeQty)
                .bizType(bizType)
                .bizId(bizId)
                .bizNo(bizNo)
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reduceMaterialStock(Long materialId, BigDecimal qty, String bizType, Long bizId, String bizNo) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        WmsMaterialStockDO stockDO = materialStockMapper.selectByMaterialId(materialId);
        if (stockDO == null || stockDO.getStockQty() == null || stockDO.getStockQty().compareTo(qty) < 0) {
            throw exception(new cn.iocoder.yudao.framework.common.exception.ErrorCode(1008000000, "材料库存不足，无法扣减"));
        }

        BigDecimal beforeQty = stockDO.getStockQty();
        WmsMaterialStockDO updateObj = new WmsMaterialStockDO();
        updateObj.setId(stockDO.getId());
        updateObj.setStockQty(beforeQty.subtract(qty));
        materialStockMapper.updateById(updateObj);

        // 记录 zn_wms_stock_record
        stockRecordService.createStockRecord(WmsStockRecordCreateReqDTO.builder()
                .itemType(WmsItemTypeEnum.MATERIAL.getType())
                .itemId(materialId)
                .changeQty(qty.negate())
                .beforeQty(beforeQty)
                .bizType(bizType)
                .bizId(bizId)
                .bizNo(bizNo)
                .build());
    }

}

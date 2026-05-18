package cn.iocoder.yudao.module.wms.service.unit;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.UNIT_NAME_DUPLICATE;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.UNIT_NOT_EXISTS;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.UNIT_USED;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;

@Service
public class WmsUnitServiceImpl implements WmsUnitService {

    @Resource
    private WmsUnitMapper unitMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_UNIT_TYPE, subType = WMS_UNIT_CREATE_SUB_TYPE, bizNo = "{{#unit.id}}",
            success = WMS_UNIT_CREATE_SUCCESS)
    public Long createUnit(WmsUnitSaveReqVO createReqVO) {
        validateUnitNameUnique(null, createReqVO.getName());

        WmsUnitDO unit = BeanUtils.toBean(createReqVO, WmsUnitDO.class);
        unitMapper.insert(unit);

        LogRecordContext.putVariable("unit", unit);
        return unit.getId();
    }

    @Override
    @LogRecord(type = WMS_UNIT_TYPE, subType = WMS_UNIT_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = WMS_UNIT_UPDATE_SUCCESS)
    public void updateUnit(WmsUnitSaveReqVO updateReqVO) {
        WmsUnitDO unit = validateUnitExists(updateReqVO.getId());
        validateUnitNameUnique(updateReqVO.getId(), updateReqVO.getName());

        WmsUnitDO updateObj = BeanUtils.toBean(updateReqVO, WmsUnitDO.class);
        unitMapper.updateById(updateObj);

        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(unit, WmsUnitSaveReqVO.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_UNIT_TYPE, subType = WMS_UNIT_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_UNIT_DELETE_SUCCESS)
    public void deleteUnit(Long id) {
        WmsUnitDO unit = validateUnitExists(id);
        validateUnitNotUsed(id);
        jdbcTemplate.execute("DELETE FROM zn_wms_unit WHERE id = " + id);
        LogRecordContext.putVariable("unit", unit);
    }

    @Override
    @LogRecord(type = WMS_UNIT_TYPE, subType = WMS_UNIT_STATUS_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_UNIT_STATUS_SUCCESS)
    public void updateUnitStatus(Long id, Integer status) {
        WmsUnitDO unit = validateUnitExists(id);
        WmsUnitDO updateObj = new WmsUnitDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        unitMapper.updateById(updateObj);
        LogRecordContext.putVariable("unit", unit);
        LogRecordContext.putVariable("status", status);
    }

    @Override
    public WmsUnitDO getUnit(Long id) {
        return unitMapper.selectById(id);
    }

    @Override
    public PageResult<WmsUnitDO> getUnitPage(WmsUnitPageReqVO pageReqVO) {
        return unitMapper.selectPage(pageReqVO);
    }

    @Override
    public List<WmsUnitRespVO> getUnitSimpleList() {
        List<WmsUnitDO> list = unitMapper.selectList();
        return list.stream()
                .map(unit -> {
                    WmsUnitRespVO vo = new WmsUnitRespVO();
                    vo.setId(unit.getId());
                    vo.setName(unit.getName());
                    vo.setShortName(unit.getShortName());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private WmsUnitDO validateUnitExists(Long id) {
        WmsUnitDO unit = unitMapper.selectById(id);
        if (unit == null) {
            throw exception(UNIT_NOT_EXISTS);
        }
        return unit;
    }

    private void validateUnitNameUnique(Long id, String name) {
        if (StrUtil.isBlank(name)) {
            return;
        }
        WmsUnitDO unit = unitMapper.selectByName(name);
        if (unit == null) {
            return;
        }
        if (id == null) {
            throw exception(UNIT_NAME_DUPLICATE);
        }
        if (!unit.getId().equals(id)) {
            throw exception(UNIT_NAME_DUPLICATE);
        }
    }

    private void validateUnitNotUsed(Long id) {
        if (countUsed("zn_wms_product", id) > 0
                || countUsed("zn_wms_material", id) > 0
                || countUsed("zn_wms_tool", id) > 0) {
            throw exception(UNIT_USED);
        }
    }

    private long countUsed(String tableName, Long unitId) {
        if (!existsTable(tableName) || !existsColumn(tableName, "unit_id")) {
            return 0;
        }
        boolean hasDeleted = existsColumn(tableName, "deleted");
        String sql = hasDeleted ?
                "SELECT COUNT(1) FROM " + tableName + " WHERE unit_id = ? AND deleted = b'0'" :
                "SELECT COUNT(1) FROM " + tableName + " WHERE unit_id = ?";
        Long count = jdbcTemplate.queryForObject(sql, Long.class, unitId);
        return count == null ? 0 : count;
    }

    private boolean existsTable(String tableName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM information_schema.TABLES WHERE TABLE_SCHEMA = (SELECT DATABASE()) AND TABLE_NAME = ?",
                Integer.class, tableName);
        return count != null && count > 0;
    }

    private boolean existsColumn(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = (SELECT DATABASE()) AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class, tableName, columnName);
        return count != null && count > 0;
    }

}

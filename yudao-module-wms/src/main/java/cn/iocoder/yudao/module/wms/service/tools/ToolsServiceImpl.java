package cn.iocoder.yudao.module.wms.service.tools;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsImportRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsImportVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolStockDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolsDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import cn.iocoder.yudao.module.wms.dal.mysql.tools.ToolStockMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.tools.ToolsMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.TOOLS_BORROWED_NOT_ZERO;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.TOOLS_NAME_DUPLICATE;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.TOOLS_NOT_EXISTS;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.UNIT_NOT_EXISTS;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;

/**
 * 工具 Service 实现类
 */
@Service
@Validated
public class ToolsServiceImpl implements ToolsService {

    @Resource
    private ToolsMapper toolsMapper;
    @Resource
    private ToolStockMapper toolStockMapper;
    @Resource
    private WmsUnitMapper unitMapper;
    @Resource
    private cn.iocoder.yudao.module.wms.dal.mysql.toolborrow.ToolLoanItemMapper toolLoanItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_TOOLS_TYPE, subType = WMS_TOOLS_CREATE_SUB_TYPE, bizNo = "{{#_ret}}",
            success = WMS_TOOLS_CREATE_SUCCESS)
    public Long createTools(ToolsSaveReqVO createReqVO) {
        if (toolsMapper.selectCountByToolName(createReqVO.getToolName()) > 0L) {
            throw exception(TOOLS_NAME_DUPLICATE);
        }
        ToolsDO tools = BeanUtils.toBean(createReqVO, ToolsDO.class);
        if (createReqVO.getUnitId() != null) {
            tools.setUnitId(createReqVO.getUnitId());
        }
        if (tools.getStatus() == null) {
            tools.setStatus(1);
        }
        try {
            toolsMapper.insert(tools);
        } catch (DuplicateKeyException e) {
            throw exception(TOOLS_NAME_DUPLICATE);
        }

        ToolStockDO stock = new ToolStockDO();
        stock.setToolId(tools.getId());
        stock.setStockQty(BigDecimal.valueOf(createReqVO.getStockNum() == null ? 0 : Math.max(createReqVO.getStockNum(), 0)));
        stock.setStatus(1);
        toolStockMapper.insert(stock);

        fillExtFields(Collections.singletonList(tools));
        LogRecordContext.putVariable("tools", tools);
        return tools.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_TOOLS_TYPE, subType = WMS_TOOLS_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = WMS_TOOLS_UPDATE_SUCCESS)
    public void updateTools(ToolsSaveReqVO updateReqVO) {
        ToolsDO old = validateToolsExists(updateReqVO.getId());

        ToolsDO updateObj = BeanUtils.toBean(updateReqVO, ToolsDO.class);
        if (updateReqVO.getUnitId() != null) {
            updateObj.setUnitId(updateReqVO.getUnitId());
        }
        toolsMapper.updateById(updateObj);

        if (updateReqVO.getStockNum() != null) {
            ToolStockDO stock = toolStockMapper.selectByToolId(updateReqVO.getId());
            BigDecimal stockQty = BigDecimal.valueOf(Math.max(updateReqVO.getStockNum(), 0));
            if (stock == null) {
                ToolStockDO create = new ToolStockDO();
                create.setToolId(updateReqVO.getId());
                create.setStockQty(stockQty);
                create.setStatus(1);
                toolStockMapper.insert(create);
            } else {
                ToolStockDO stockUpdate = new ToolStockDO();
                stockUpdate.setId(stock.getId());
                stockUpdate.setStockQty(stockQty);
                toolStockMapper.updateById(stockUpdate);
            }
        }

        fillExtFields(Collections.singletonList(old));
        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(old, ToolsSaveReqVO.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_TOOLS_TYPE, subType = WMS_TOOLS_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_TOOLS_DELETE_SUCCESS)
    public void deleteTools(Long id) {
        ToolsDO tools = validateToolsExists(id);
        int borrowedNum = getBorrowedNumByToolId(id);
        if (borrowedNum > 0) {
            throw exception(TOOLS_BORROWED_NOT_ZERO, borrowedNum);
        }
        toolsMapper.physicalDeleteById(id);
        toolStockMapper.physicalDeleteByToolId(id);
        LogRecordContext.putVariable("tools", tools);
    }

    private int getBorrowedNumByToolId(Long toolId) {
        List<cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolLoanItemDO> items =
                toolLoanItemMapper.selectListByToolIds(Collections.singletonList(toolId));
        int borrowedNum = 0;
        for (cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolLoanItemDO item : items) {
            int loanQty = item.getLoanQty() != null ? item.getLoanQty().intValue() : 0;
            int returnQty = item.getReturnQty() != null ? item.getReturnQty().intValue() : 0;
            borrowedNum += Math.max(0, loanQty - returnQty);
        }
        return borrowedNum;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_TOOLS_TYPE, subType = WMS_TOOLS_DELETE_SUB_TYPE, bizNo = "0",
            success = WMS_TOOLS_BATCH_DELETE_SUCCESS)
    public void deleteToolsListByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        ids.forEach(this::deleteTools);
    }

    private ToolsDO validateToolsExists(Long id) {
        ToolsDO tools = toolsMapper.selectById(id);
        if (tools == null) {
            throw exception(TOOLS_NOT_EXISTS);
        }
        return tools;
    }

    @Override
    public ToolsDO getTools(Long id) {
        ToolsDO tool = toolsMapper.selectById(id);
        if (tool != null) {
            fillExtFields(Collections.singletonList(tool));
        }
        return tool;
    }

    @Override
    public PageResult<ToolsDO> getToolsPage(ToolsPageReqVO pageReqVO) {
        PageResult<ToolsDO> pageResult = toolsMapper.selectPage(pageReqVO);
        fillExtFields(pageResult.getList());
        return pageResult;
    }

    @Override
    public List<ToolsDO> getToolsSimpleList() {
        List<ToolsDO> list = toolsMapper.selectList();
        fillExtFields(list);
        return list;
    }

    private void fillExtFields(List<ToolsDO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> toolIds = list.stream().map(ToolsDO::getId).filter(Objects::nonNull).toList();
        List<Long> unitIds = list.stream().map(ToolsDO::getUnitId).filter(Objects::nonNull).distinct().toList();

        Map<Long, ToolStockDO> stockMap = toolIds.isEmpty() ? Collections.emptyMap() :
                toolStockMapper.selectListByToolIds(toolIds).stream()
                        .collect(Collectors.toMap(ToolStockDO::getToolId, s -> s, (a, b) -> a));
        Map<Long, WmsUnitDO> unitMap = unitIds.isEmpty() ? Collections.emptyMap() :
                unitMapper.selectBatchIds(unitIds).stream()
                        .collect(Collectors.toMap(WmsUnitDO::getId, u -> u, (a, b) -> a));
        Map<Long, Integer> borrowedMap = new HashMap<>();
        if (!toolIds.isEmpty()) {
            List<cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolLoanItemDO> items =
                    toolLoanItemMapper.selectListByToolIds(toolIds);
            for (cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolLoanItemDO item : items) {
                Integer current = borrowedMap.getOrDefault(item.getToolId(), 0);
                int loanQty = item.getLoanQty() != null ? item.getLoanQty().intValue() : 0;
                int returnQty = item.getReturnQty() != null ? item.getReturnQty().intValue() : 0;
                borrowedMap.put(item.getToolId(), current + Math.max(0, loanQty - returnQty));
            }
        }

        for (ToolsDO item : list) {
            ToolStockDO stock = stockMap.get(item.getId());
            item.setStockNum(stock == null || stock.getStockQty() == null ? 0 : stock.getStockQty().intValue());
            item.setBorrowedNum(borrowedMap.getOrDefault(item.getId(), 0));
            WmsUnitDO unit = unitMap.get(item.getUnitId());
            item.setUnit(unit == null ? null : unit.getName());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToolsImportRespVO importTools(List<ToolsImportVO> list, Boolean updateSupport) {
        if (CollUtil.isEmpty(list)) {
            throw exception(TOOLS_NOT_EXISTS);
        }

        Long tenantId = TenantContextHolder.getTenantId();
        System.out.println("========== Import start, TenantContextHolder tenantId: " + tenantId);
        if (tenantId == null) {
            LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
            if (loginUser != null) {
                tenantId = loginUser.getTenantId();
                System.out.println("========== Import using LoginUser tenantId: " + tenantId);
                TenantContextHolder.setTenantId(tenantId);
            }
        }

        List<String> createNames = new ArrayList<>();
        List<String> updateNames = new ArrayList<>();
        Map<String, String> failureNames = new LinkedHashMap<>();

        for (ToolsImportVO importVO : list) {
            try {
                String toolName = importVO.getToolName();
                if (StrUtil.isBlank(toolName)) {
                    failureNames.put("【空白】", "工具名称为空");
                    continue;
                }

                ToolsDO existTool = toolsMapper.selectByToolName(toolName);
                if (existTool != null) {
                    if (updateSupport) {
                        existTool.setSpec1(importVO.getSpec1());
                        existTool.setSpec2(importVO.getSpec2());
                        existTool.setSpec3(importVO.getSpec3());
                        existTool.setRemark(importVO.getRemark());
                        toolsMapper.updateById(existTool);

                        if (importVO.getStockNum() != null) {
                            ToolStockDO stock = toolStockMapper.selectByToolId(existTool.getId());
                            if (stock == null) {
                                ToolStockDO newStock = new ToolStockDO();
                                newStock.setTenantId(tenantId);
                                newStock.setToolId(existTool.getId());
                                newStock.setStockQty(BigDecimal.valueOf(Math.max(importVO.getStockNum(), 0)));
                                newStock.setStatus(1);
                                toolStockMapper.insert(newStock);
                            } else {
                                ToolStockDO stockUpdate = new ToolStockDO();
                                stockUpdate.setId(stock.getId());
                                stockUpdate.setStockQty(BigDecimal.valueOf(Math.max(importVO.getStockNum(), 0)));
                                toolStockMapper.updateById(stockUpdate);
                            }
                        }
                        updateNames.add(toolName);
                    } else {
                        failureNames.put(toolName, "数据已存在");
                    }
                } else {
                    WmsUnitDO unit = StrUtil.isNotBlank(importVO.getUnitName())
                            ? unitMapper.selectByName(importVO.getUnitName()) : null;

                    ToolsDO tools = new ToolsDO();
                    tools.setTenantId(tenantId);
                    tools.setToolName(toolName);
                    tools.setSpec1(importVO.getSpec1());
                    tools.setSpec2(importVO.getSpec2());
                    tools.setSpec3(importVO.getSpec3());
                    tools.setUnitId(unit != null ? unit.getId() : null);
                    tools.setStatus(1);
                    tools.setRemark(importVO.getRemark());
                    toolsMapper.insert(tools);

                    ToolStockDO stock = new ToolStockDO();
                    stock.setTenantId(tenantId);
                    stock.setToolId(tools.getId());
                    stock.setStockQty(BigDecimal.valueOf(importVO.getStockNum() != null ? Math.max(importVO.getStockNum(), 0) : 0));
                    stock.setStatus(1);
                    toolStockMapper.insert(stock);

                    createNames.add(toolName);
                }
            } catch (Exception e) {
                failureNames.put(importVO.getToolName(), e.getMessage());
            }
        }

        return ToolsImportRespVO.builder()
                .createNames(createNames != null ? createNames : new ArrayList<>())
                .updateNames(updateNames != null ? updateNames : new ArrayList<>())
                .failureNames(failureNames != null ? failureNames : new LinkedHashMap<>())
                .build();
    }
}

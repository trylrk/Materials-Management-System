package cn.iocoder.yudao.module.wms.service.toolborrow;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo.ToolBorrowPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo.ToolBorrowSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolBorrowDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolLoanItemDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolStockDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolsDO;
import cn.iocoder.yudao.module.wms.dal.mysql.project.WmsProjectMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.toolborrow.ToolBorrowMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.toolborrow.ToolLoanItemMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.tools.ToolStockMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.tools.ToolsMapper;
import cn.iocoder.yudao.module.wms.enums.WmsItemTypeEnum;
import cn.iocoder.yudao.module.wms.service.stockrecord.WmsStockRecordService;
import cn.iocoder.yudao.module.wms.service.stockrecord.dto.WmsStockRecordCreateReqDTO;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;

/**
 * 工具借还 Service 实现（基于 zn_wms_tool_loan + zn_wms_tool_loan_item）
 */
@Service
@Validated
public class ToolBorrowServiceImpl implements ToolBorrowService {

    @Resource
    private ToolBorrowMapper toolBorrowMapper;
    @Resource
    private ToolLoanItemMapper toolLoanItemMapper;
    @Resource
    private ToolsMapper toolsMapper;
    @Resource
    private ToolStockMapper toolStockMapper;
    @Resource
    private WmsProjectMapper projectMapper;
    @Resource
    private WmsStockRecordService stockRecordService;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_TOOL_BORROW_TYPE, subType = WMS_TOOL_BORROW_CREATE_SUB_TYPE, bizNo = "{{#_ret}}",
            success = WMS_TOOL_BORROW_CREATE_SUCCESS)
    public Long createToolBorrow(ToolBorrowSaveReqVO createReqVO) {
        validateBorrowNum(createReqVO.getBorrowNum());
        ToolsDO tool = validateToolExists(createReqVO.getToolId());
        validateProjectExists(createReqVO.getProjectId());

        Integer returned = Objects.equals(createReqVO.getReturned(), 1) ? 1 : 0;
        BigDecimal loanQty = BigDecimal.valueOf(createReqVO.getBorrowNum());
        BigDecimal returnQty = returned == 1 ? loanQty : BigDecimal.ZERO;

        ToolBorrowDO loan = new ToolBorrowDO();
        loan.setLoanNo(generateLoanNo());
        loan.setProjectId(createReqVO.getProjectId());
        loan.setBorrowTime(createReqVO.getBorrowTime() != null ? createReqVO.getBorrowTime() : LocalDateTime.now());
        loan.setReturnTime(returned == 1 ?
                (createReqVO.getReturnTime() != null ? createReqVO.getReturnTime() : LocalDateTime.now()) : null);
        loan.setBizStatus(returned == 1 ? 2 : 1);
        loan.setConfirmTime(LocalDateTime.now());
        loan.setStatus(1);
        loan.setRemark(createReqVO.getRemark());
        toolBorrowMapper.insert(loan);

        ToolLoanItemDO item = new ToolLoanItemDO();
        item.setLoanId(loan.getId());
        item.setToolId(tool.getId());
        item.setLoanQty(loanQty);
        item.setReturnQty(returnQty);
        item.setStatus(1);
        item.setRemark(createReqVO.getRemark());
        toolLoanItemMapper.insert(item);

        if (returned == 0) {
            reduceToolStock(tool.getId(), loanQty, "TOOL_LOAN_OUT", loan.getId(), loan.getLoanNo());
        }

        ToolBorrowDO logDO = buildResp(loan, item, tool);
        LogRecordContext.putVariable("toolBorrow", logDO);
        return loan.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_TOOL_BORROW_TYPE, subType = WMS_TOOL_BORROW_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = WMS_TOOL_BORROW_UPDATE_SUCCESS)
    public void updateToolBorrow(ToolBorrowSaveReqVO updateReqVO) {
        ToolBorrowDO oldLoan = validateToolBorrowExists(updateReqVO.getId());
        ToolLoanItemDO oldItem = validateLoanMainItemExists(updateReqVO.getId());

        validateBorrowNum(updateReqVO.getBorrowNum());
        ToolsDO newTool = validateToolExists(updateReqVO.getToolId());
        validateProjectExists(updateReqVO.getProjectId());

        Integer newReturned = Objects.equals(updateReqVO.getReturned(), 1) ? 1 : 0;
        BigDecimal newLoanQty = BigDecimal.valueOf(updateReqVO.getBorrowNum());
        BigDecimal newReturnQty = newReturned == 1 ? newLoanQty : BigDecimal.ZERO;

        ToolBorrowDO updateLoan = new ToolBorrowDO();
        updateLoan.setId(updateReqVO.getId());
        updateLoan.setProjectId(updateReqVO.getProjectId());
        updateLoan.setBorrowTime(updateReqVO.getBorrowTime() != null ? updateReqVO.getBorrowTime() : oldLoan.getBorrowTime());
        updateLoan.setReturnTime(newReturned == 1 ?
                (updateReqVO.getReturnTime() != null ? updateReqVO.getReturnTime() : LocalDateTime.now()) : null);
        updateLoan.setBizStatus(newReturned == 1 ? 2 : 1);
        updateLoan.setRemark(updateReqVO.getRemark());
        toolBorrowMapper.updateById(updateLoan);

        ToolLoanItemDO updateItem = new ToolLoanItemDO();
        updateItem.setId(oldItem.getId());
        updateItem.setToolId(newTool.getId());
        updateItem.setLoanQty(newLoanQty);
        updateItem.setReturnQty(newReturnQty);
        updateItem.setRemark(updateReqVO.getRemark());
        toolLoanItemMapper.updateById(updateItem);

        BigDecimal oldOutstanding = calcOutstanding(oldItem.getLoanQty(), oldItem.getReturnQty());
        BigDecimal newOutstanding = calcOutstanding(newLoanQty, newReturnQty);

        if (Objects.equals(oldItem.getToolId(), newTool.getId())) {
            BigDecimal diff = newOutstanding.subtract(oldOutstanding);
            if (diff.compareTo(BigDecimal.ZERO) > 0) {
                reduceToolStock(newTool.getId(), diff, "TOOL_LOAN_OUT", oldLoan.getId(), oldLoan.getLoanNo());
            } else if (diff.compareTo(BigDecimal.ZERO) < 0) {
                increaseToolStock(newTool.getId(), diff.abs(), "TOOL_LOAN_IN", oldLoan.getId(), oldLoan.getLoanNo());
            }
        } else {
            if (oldOutstanding.compareTo(BigDecimal.ZERO) > 0) {
                increaseToolStock(oldItem.getToolId(), oldOutstanding, "TOOL_LOAN_IN", oldLoan.getId(), oldLoan.getLoanNo());
            }
            if (newOutstanding.compareTo(BigDecimal.ZERO) > 0) {
                reduceToolStock(newTool.getId(), newOutstanding, "TOOL_LOAN_OUT", oldLoan.getId(), oldLoan.getLoanNo());
            }
        }

        ToolBorrowDO oldResp = buildResp(oldLoan, oldItem, validateToolExists(oldItem.getToolId()));
        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(oldResp, ToolBorrowSaveReqVO.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_TOOL_BORROW_TYPE, subType = WMS_TOOL_BORROW_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_TOOL_BORROW_DELETE_SUCCESS)
    public void deleteToolBorrow(Long id) {
        ToolBorrowDO loan = validateToolBorrowExists(id);
        ToolLoanItemDO item = validateLoanMainItemExists(id);

        BigDecimal outstanding = calcOutstanding(item.getLoanQty(), item.getReturnQty());
        if (outstanding.compareTo(BigDecimal.ZERO) > 0) {
            increaseToolStock(item.getToolId(), outstanding, "TOOL_LOAN_IN", loan.getId(), loan.getLoanNo());
        }

        toolLoanItemMapper.deleteByLoanId(id);
        toolBorrowMapper.deleteById(id);

        ToolBorrowDO logDO = buildResp(loan, item, validateToolExists(item.getToolId()));
        LogRecordContext.putVariable("toolBorrow", logDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_TOOL_BORROW_TYPE, subType = WMS_TOOL_BORROW_DELETE_SUB_TYPE, bizNo = "0",
            success = WMS_TOOL_BORROW_BATCH_DELETE_SUCCESS)
    public void deleteToolBorrowListByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        ids.forEach(this::deleteToolBorrow);
    }

    private ToolBorrowDO validateToolBorrowExists(Long id) {
        ToolBorrowDO toolBorrow = toolBorrowMapper.selectById(id);
        if (toolBorrow == null) {
            throw exception(TOOL_BORROW_NOT_EXISTS);
        }
        return toolBorrow;
    }

    private ToolLoanItemDO validateLoanMainItemExists(Long loanId) {
        List<ToolLoanItemDO> items = toolLoanItemMapper.selectListByLoanId(loanId);
        if (CollUtil.isEmpty(items)) {
            throw exception(TOOL_BORROW_NOT_EXISTS);
        }
        return items.get(0);
    }

    private ToolsDO validateToolExists(Long toolId) {
        ToolsDO tool = toolsMapper.selectById(toolId);
        if (tool == null) {
            throw exception(TOOLS_NOT_EXISTS);
        }
        return tool;
    }

    private void validateProjectExists(Long projectId) {
        if (projectId == null) {
            return;
        }
        WmsProjectDO project = projectMapper.selectById(projectId);
        if (project == null) {
            throw exception(PROJECT_NOT_EXISTS);
        }
    }

    private void validateBorrowNum(Integer borrowNum) {
        if (borrowNum == null || borrowNum < 0) {
            throw exception(TOOLS_BORROW_NUM_INVALID);
        }
    }

    @Override
    public ToolBorrowDO getToolBorrow(Long id) {
        ToolBorrowDO loan = toolBorrowMapper.selectById(id);
        if (loan == null) {
            return null;
        }
        ToolLoanItemDO item = validateLoanMainItemExists(id);
        ToolsDO tool = validateToolExists(item.getToolId());
        return buildResp(loan, item, tool);
    }

    @Override
    public PageResult<ToolBorrowDO> getToolBorrowPage(ToolBorrowPageReqVO pageReqVO) {
        List<ToolBorrowDO> loans = toolBorrowMapper.selectListByReq(pageReqVO);
        if (CollUtil.isEmpty(loans)) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }

        List<Long> loanIds = loans.stream().map(ToolBorrowDO::getId).toList();
        List<ToolLoanItemDO> items = toolLoanItemMapper.selectListByLoanIds(loanIds);
        Map<Long, ToolLoanItemDO> itemMap = items.stream().collect(Collectors.toMap(ToolLoanItemDO::getLoanId, i -> i, (a, b) -> a));

        List<Long> toolIds = items.stream().map(ToolLoanItemDO::getToolId).distinct().toList();
        Map<Long, ToolsDO> toolMap = toolsMapper.selectBatchIds(toolIds).stream().collect(Collectors.toMap(ToolsDO::getId, t -> t, (a, b) -> a));

        List<ToolBorrowDO> all = new ArrayList<>();
        for (ToolBorrowDO loan : loans) {
            ToolLoanItemDO item = itemMap.get(loan.getId());
            if (item == null) {
                continue;
            }
            ToolsDO tool = toolMap.get(item.getToolId());
            if (tool == null) {
                continue;
            }
            ToolBorrowDO resp = buildResp(loan, item, tool);

            if (pageReqVO.getToolId() != null && !Objects.equals(resp.getToolId(), pageReqVO.getToolId())) {
                continue;
            }
            if (pageReqVO.getBorrowNum() != null && !Objects.equals(resp.getBorrowNum(), pageReqVO.getBorrowNum())) {
                continue;
            }
            if (pageReqVO.getReturned() != null && !Objects.equals(resp.getReturned(), pageReqVO.getReturned())) {
                continue;
            }
            if (pageReqVO.getToolName() != null && (resp.getToolName() == null || !resp.getToolName().contains(pageReqVO.getToolName()))) {
                continue;
            }
            if (pageReqVO.getBorrowerName() != null && (resp.getBorrowerName() == null || !resp.getBorrowerName().contains(pageReqVO.getBorrowerName()))) {
                continue;
            }
            all.add(resp);
        }

        int pageNo = pageReqVO.getPageNo() == null ? 1 : pageReqVO.getPageNo();
        int pageSize = pageReqVO.getPageSize() == null ? 10 : pageReqVO.getPageSize();
        if (pageSize < 0) {
            return new PageResult<>(all, (long) all.size());
        }
        int from = Math.max(0, (pageNo - 1) * pageSize);
        int to = Math.min(all.size(), from + pageSize);
        List<ToolBorrowDO> pageList = from >= all.size() ? Collections.emptyList() : all.subList(from, to);
        return new PageResult<>(pageList, (long) all.size());
    }

    private ToolBorrowDO buildResp(ToolBorrowDO loan, ToolLoanItemDO item, ToolsDO tool) {
        ToolBorrowDO resp = BeanUtils.toBean(loan, ToolBorrowDO.class);
        resp.setToolId(item.getToolId());
        resp.setToolName(tool.getToolName());
        resp.setBorrowNum(item.getLoanQty() == null ? 0 : item.getLoanQty().intValue());
        int returned = item.getReturnQty() != null && item.getLoanQty() != null
                && item.getReturnQty().compareTo(item.getLoanQty()) >= 0 ? 1 : 0;
        resp.setReturned(returned);
        if (returned == 1 && resp.getReturnTime() == null) {
            resp.setReturnTime(resp.getUpdateTime() != null ? resp.getUpdateTime() : LocalDateTime.now());
        }
        if (loan.getProjectId() != null) {
            WmsProjectDO project = projectMapper.selectById(loan.getProjectId());
            resp.setProjectName(project != null ? project.getName() : null);
        }
        if (loan.getCreator() != null) {
            try {
                Long borrowerId = Long.parseLong(loan.getCreator());
                resp.setBorrowerId(borrowerId);
                var user = adminUserApi.getUser(borrowerId);
                resp.setBorrowerName(user != null ? user.getNickname() : null);
            } catch (NumberFormatException ignored) {
            }
        }
        return resp;
    }

    private BigDecimal calcOutstanding(BigDecimal loanQty, BigDecimal returnQty) {
        BigDecimal loan = loanQty == null ? BigDecimal.ZERO : loanQty;
        BigDecimal returned = returnQty == null ? BigDecimal.ZERO : returnQty;
        BigDecimal outstanding = loan.subtract(returned);
        return outstanding.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : outstanding;
    }

    private void reduceToolStock(Long toolId, BigDecimal qty, String bizType, Long bizId, String bizNo) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        ToolStockDO stock = toolStockMapper.selectByToolId(toolId);
        if (stock == null || stock.getStockQty() == null || stock.getStockQty().compareTo(qty) < 0) {
            throw exception(TOOLS_STOCK_NOT_ENOUGH);
        }

        BigDecimal before = stock.getStockQty();
        ToolStockDO update = new ToolStockDO();
        update.setId(stock.getId());
        update.setStockQty(before.subtract(qty));
        toolStockMapper.updateById(update);

        stockRecordService.createStockRecord(WmsStockRecordCreateReqDTO.builder()
                .itemType(WmsItemTypeEnum.TOOL.getType())
                .itemId(toolId)
                .changeQty(qty.negate())
                .beforeQty(before)
                .bizType(bizType)
                .bizId(bizId)
                .bizNo(bizNo)
                .build());
    }

    private void increaseToolStock(Long toolId, BigDecimal qty, String bizType, Long bizId, String bizNo) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        ToolStockDO stock = toolStockMapper.selectByToolId(toolId);
        BigDecimal before = BigDecimal.ZERO;
        if (stock == null) {
            ToolStockDO create = new ToolStockDO();
            create.setToolId(toolId);
            create.setStockQty(qty);
            create.setStatus(1);
            toolStockMapper.insert(create);
        } else {
            before = stock.getStockQty() == null ? BigDecimal.ZERO : stock.getStockQty();
            ToolStockDO update = new ToolStockDO();
            update.setId(stock.getId());
            update.setStockQty(before.add(qty));
            toolStockMapper.updateById(update);
        }

        stockRecordService.createStockRecord(WmsStockRecordCreateReqDTO.builder()
                .itemType(WmsItemTypeEnum.TOOL.getType())
                .itemId(toolId)
                .changeQty(qty)
                .beforeQty(before)
                .bizType(bizType)
                .bizId(bizId)
                .bizNo(bizNo)
                .build());
    }

    private String generateLoanNo() {
        String loanNo;
        do {
            loanNo = "JH" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + RandomUtil.randomNumbers(4);
        } while (toolBorrowMapper.selectByLoanNo(loanNo) != null);
        return loanNo;
    }
}

package cn.iocoder.yudao.module.wms.controller.admin.toolborrow;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo.ToolBorrowPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo.ToolBorrowRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo.ToolBorrowSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolBorrowDO;
import cn.iocoder.yudao.module.wms.service.toolborrow.ToolBorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 工具借还")
@RestController
@RequestMapping("/wms/tool-loan")
@Validated
public class ToolBorrowController {

    @Resource
    private ToolBorrowService toolBorrowService;

    @PostMapping("/create")
    @Operation(summary = "创建工具借还")
    @PreAuthorize("@ss.hasPermission('wms:toolLoan:create')")
    public CommonResult<Long> createToolBorrow(@Valid @RequestBody ToolBorrowSaveReqVO createReqVO) {
        return success(toolBorrowService.createToolBorrow(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新工具借还")
    @PreAuthorize("@ss.hasPermission('wms:toolLoan:update') or @ss.hasPermission('wms:toolLoan:return')")
    public CommonResult<Boolean> updateToolBorrow(@Valid @RequestBody ToolBorrowSaveReqVO updateReqVO) {
        toolBorrowService.updateToolBorrow(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除工具借还")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:toolLoan:delete')")
    public CommonResult<Boolean> deleteToolBorrow(@RequestParam("id") Long id) {
        toolBorrowService.deleteToolBorrow(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除工具借还")
    @PreAuthorize("@ss.hasPermission('wms:toolLoan:delete')")
    public CommonResult<Boolean> deleteToolBorrowList(@RequestParam("ids") List<Long> ids) {
        toolBorrowService.deleteToolBorrowListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得工具借还")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:tool:query') or @ss.hasPermission('wms:toolLoan:query')")
    public CommonResult<ToolBorrowRespVO> getToolBorrow(@RequestParam("id") Long id) {
        ToolBorrowDO toolBorrow = toolBorrowService.getToolBorrow(id);
        return success(BeanUtils.toBean(toolBorrow, ToolBorrowRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得工具借还分页")
    @PreAuthorize("@ss.hasPermission('wms:tool:query') or @ss.hasPermission('wms:toolLoan:query')")
    public CommonResult<PageResult<ToolBorrowRespVO>> getToolBorrowPage(@Valid ToolBorrowPageReqVO pageReqVO) {
        PageResult<ToolBorrowDO> pageResult = toolBorrowService.getToolBorrowPage(pageReqVO);
        List<ToolBorrowRespVO> voList = pageResult.getList().stream().map(loan -> {
            ToolBorrowRespVO vo = new ToolBorrowRespVO();
            vo.setId(loan.getId());
            vo.setToolId(loan.getToolId());
            vo.setLoanNo(loan.getLoanNo());
            vo.setProjectName(loan.getProjectName());
            vo.setToolName(loan.getToolName());
            vo.setBorrowerName(loan.getBorrowerName());
            vo.setBorrowNum(loan.getBorrowNum());
            vo.setBorrowTime(loan.getBorrowTime());
            vo.setReturned(loan.getReturned());
            vo.setReturnedStr(loan.getReturned() != null && loan.getReturned() == 1 ? "是" : "否");
            vo.setReturnTime(loan.getReturnTime());
            vo.setRemark(loan.getRemark());
            return vo;
        }).toList();
        return success(new PageResult<>(voList, pageResult.getTotal()));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出工具借还 Excel")
    @PreAuthorize("@ss.hasPermission('wms:toolLoan:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportToolBorrowExcel(@Valid ToolBorrowPageReqVO pageReqVO,
                                      HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ToolBorrowDO> list = toolBorrowService.getToolBorrowPage(pageReqVO).getList();
        List<ToolBorrowRespVO> voList = list.stream().map(loan -> {
            ToolBorrowRespVO vo = new ToolBorrowRespVO();
            vo.setId(loan.getId());
            vo.setToolId(loan.getToolId());
            vo.setLoanNo(loan.getLoanNo());
            vo.setProjectName(loan.getProjectName());
            vo.setToolName(loan.getToolName());
            vo.setBorrowerName(loan.getBorrowerName());
            vo.setBorrowNum(loan.getBorrowNum());
            vo.setBorrowTime(loan.getBorrowTime());
            vo.setReturned(loan.getReturned());
            vo.setReturnedStr(loan.getReturned() != null && loan.getReturned() == 1 ? "是" : "否");
            vo.setReturnTime(loan.getReturnTime());
            vo.setRemark(loan.getRemark());
            return vo;
        }).sorted((a, b) -> {
            if (!Objects.equals(a.getReturned(), b.getReturned())) {
                return Integer.compare(a.getReturned() == null ? 0 : a.getReturned(), b.getReturned() == null ? 0 : b.getReturned());
            }
            if (a.getBorrowTime() == null && b.getBorrowTime() == null) return 0;
            if (a.getBorrowTime() == null) return 1;
            if (b.getBorrowTime() == null) return -1;
            return b.getBorrowTime().compareTo(a.getBorrowTime());
        }).toList();
        ExcelUtils.write(response, "工具借还.xls", "数据", ToolBorrowRespVO.class, voList);
    }

}

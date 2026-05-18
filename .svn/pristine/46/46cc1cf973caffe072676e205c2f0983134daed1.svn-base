package cn.iocoder.yudao.module.wms.controller.admin.tools;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.alibaba.excel.EasyExcel;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsImportRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsImportVO;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import java.util.Map;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolsDO;
import cn.iocoder.yudao.module.wms.service.tools.ToolsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 工具")
@RestController
@RequestMapping("/wms/tool")
@Validated
public class ToolsController {

    private static final Logger log = LoggerFactory.getLogger(ToolsController.class);

    @Resource
    private ToolsService toolsService;

    @PostMapping("/create")
    @Operation(summary = "创建工具")
    @PreAuthorize("@ss.hasPermission('wms:tool:create')")
    public CommonResult<Long> createTools(@Valid @RequestBody ToolsSaveReqVO createReqVO) {
        return success(toolsService.createTools(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新工具")
    @PreAuthorize("@ss.hasPermission('wms:tool:update')")
    public CommonResult<Boolean> updateTools(@Valid @RequestBody ToolsSaveReqVO updateReqVO) {
        toolsService.updateTools(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除工具")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:tool:delete')")
    public CommonResult<Boolean> deleteTools(@RequestParam("id") Long id) {
        toolsService.deleteTools(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除工具")
    @PreAuthorize("@ss.hasPermission('wms:tool:delete')")
    public CommonResult<Boolean> deleteToolsList(@RequestParam("ids") List<Long> ids) {
        toolsService.deleteToolsListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得工具")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:tool:query')")
    public CommonResult<ToolsRespVO> getTools(@RequestParam("id") Long id) {
        ToolsDO tools = toolsService.getTools(id);
        return success(BeanUtils.toBean(tools, ToolsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得工具分页")
    @PreAuthorize("@ss.hasPermission('wms:tool:query')")
    public CommonResult<PageResult<ToolsRespVO>> getToolsPage(@Valid ToolsPageReqVO pageReqVO) {
        PageResult<ToolsDO> pageResult = toolsService.getToolsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ToolsRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得工具精简列表")
    @PreAuthorize("@ss.hasPermission('wms:tool:query') or true")
    public CommonResult<List<ToolsRespVO>> getToolsSimpleList() {
        List<ToolsDO> list = toolsService.getToolsSimpleList();
        return success(BeanUtils.toBean(list, ToolsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出工具 Excel")
    @PreAuthorize("@ss.hasPermission('wms:tool:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportToolsExcel(@Valid ToolsPageReqVO pageReqVO,
                                 HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ToolsDO> list = toolsService.getToolsPage(pageReqVO).getList();
        List<ToolsRespVO> voList = list.stream().map(tools -> {
            ToolsRespVO vo = BeanUtils.toBean(tools, ToolsRespVO.class);
            vo.setTotalStock((tools.getStockNum() == null ? 0 : tools.getStockNum()) + (tools.getBorrowedNum() == null ? 0 : tools.getBorrowedNum()));
            vo.setUnitName(tools.getUnit());
            StringBuilder specBuilder = new StringBuilder();
            if (tools.getSpec1() != null && !tools.getSpec1().isEmpty()) {
                specBuilder.append(tools.getSpec1());
            }
            if (tools.getSpec2() != null && !tools.getSpec2().isEmpty()) {
                if (specBuilder.length() > 0) specBuilder.append(" * ");
                specBuilder.append(tools.getSpec2());
            }
            if (tools.getSpec3() != null && !tools.getSpec3().isEmpty()) {
                if (specBuilder.length() > 0) specBuilder.append(" * ");
                specBuilder.append(tools.getSpec3());
            }
            vo.setSpec(specBuilder.toString());
            vo.setStatusName(tools.getStatus() != null && tools.getStatus() == 1 ? "启用" : "禁用");
            return vo;
        }).toList();
        ExcelUtils.write(response, "工具.xls", "数据", ToolsRespVO.class, voList);
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "获得导入工具模板")
    public void importTemplate(HttpServletResponse response) throws IOException {
        List<ToolsImportVO> list = List.of();
        ExcelUtils.write(response, "工具导入模板.xls", "数据", ToolsImportVO.class, list);
    }

    @PostMapping("/import")
    @Operation(summary = "导入工具")
    @PreAuthorize("@ss.hasPermission('wms:tool:import')")
    public CommonResult<ToolsImportRespVO> importExcel(@RequestParam("file") MultipartFile file,
                                                       @RequestParam("updateSupport") Boolean updateSupport) throws IOException {
        try {
            List<Map<Integer, String>> rawData = EasyExcel.read(file.getInputStream())
                    .headRowNumber(1)
                    .doReadAllSync();
            System.out.println("========== 原始数据: " + rawData);

            List<ToolsImportVO> list = new java.util.ArrayList<>();
            for (Map<Integer, String> row : rawData) {
                ToolsImportVO vo = new ToolsImportVO();
                vo.setToolName(row.get(0));
                vo.setSpec1(row.get(1));
                vo.setSpec2(row.get(2));
                vo.setSpec3(row.get(3));
                String stockStr = row.get(4);
                vo.setStockNum(stockStr != null && !stockStr.isEmpty() ? Integer.parseInt(stockStr) : null);
                vo.setUnitName(row.get(5));
                vo.setRemark(row.get(6));
                list.add(vo);
            }
            System.out.println("========== 转换后数据: " + list);
            ToolsImportRespVO respVO = toolsService.importTools(list, updateSupport);
            return success(respVO);
        } catch (Exception e) {
            System.out.println("========== 导入异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

}

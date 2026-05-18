package cn.iocoder.yudao.module.wms.controller.admin.project;

import cn.hutool.core.convert.Convert;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectSimpleRespVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.service.project.WmsProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - WMS 项目")
@RestController
@RequestMapping("/wms/project")
@Validated
@Slf4j
public class WmsProjectController {

    @Resource
    private WmsProjectService projectService;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建项目")
    @PreAuthorize("@ss.hasPermission('wms:project:create')")
    public CommonResult<Long> createProject(@Valid @RequestBody WmsProjectSaveReqVO createReqVO) {
        return success(projectService.createProject(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新项目")
    @PreAuthorize("@ss.hasPermission('wms:project:update')")
    public CommonResult<Boolean> updateProject(@Valid @RequestBody WmsProjectSaveReqVO updateReqVO) {
        projectService.updateProject(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除项目")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:project:delete')")
    public CommonResult<Boolean> deleteProject(@RequestParam("id") Long id) {
        projectService.deleteProject(id);
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除项目")
    @PreAuthorize("@ss.hasPermission('wms:project:delete')")
    public CommonResult<Boolean> deleteProjectBatch(@RequestParam("ids") List<Long> ids) {
        ids.forEach(projectService::deleteProject);
        return success(true);
    }

    @PutMapping("/finish")
    @Operation(summary = "结束项目")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:project:finish')")
    public CommonResult<Boolean> finishProject(@RequestParam("id") Long id) {
        projectService.finishProject(id);
        return success(true);
    }

    @PutMapping("/batch-finish")
    @Operation(summary = "批量结束项目")
    @PreAuthorize("@ss.hasPermission('wms:project:finish')")
    public CommonResult<Boolean> finishProjectBatch(@RequestParam("ids") List<Long> ids) {
        ids.forEach(projectService::finishProject);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得项目")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('wms:project:query')")
    public CommonResult<WmsProjectRespVO> getProject(@RequestParam("id") Long id) {
        WmsProjectDO project = projectService.getProject(id);
        WmsProjectRespVO respVO = BeanUtils.toBean(project, WmsProjectRespVO.class);
        if (respVO != null) {
            fillUserNicknames(List.of(respVO));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得项目分页")
    @PreAuthorize("@ss.hasPermission('wms:project:query')")
    public CommonResult<PageResult<WmsProjectRespVO>> getProjectPage(@Valid WmsProjectPageReqVO pageReqVO) {
        log.info("【项目列表】搜索参数 - name: {}, code: {}, pageNo: {}, pageSize: {}", 
            pageReqVO.getName(), pageReqVO.getCode(), pageReqVO.getPageNo(), pageReqVO.getPageSize());
        PageResult<WmsProjectDO> pageResult = projectService.getProjectPage(pageReqVO);
        log.info("【项目列表】查询结果 - 总数: {}", pageResult.getTotal());
        PageResult<WmsProjectRespVO> respPageResult = BeanUtils.toBean(pageResult, WmsProjectRespVO.class);
        fillUserNicknames(respPageResult.getList());
        return success(respPageResult);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得项目精简列表")
    @PreAuthorize("@ss.hasPermission('wms:project:query') or true")
    public CommonResult<List<WmsProjectSimpleRespVO>> getProjectSimpleList() {
        return success(projectService.getProjectSimpleList());
    }

    @GetMapping("/my-project-page")
    @Operation(summary = "获得我的项目分页（当前用户负责的项目）")
    @PreAuthorize("@ss.hasPermission('wms:project:my-project:query')")
    public CommonResult<PageResult<WmsProjectRespVO>> getMyProjectPage(@Valid WmsProjectPageReqVO pageReqVO) {
        log.info("【我的项目】搜索参数 - name: {}, code: {}, pageNo: {}, pageSize: {}", 
            pageReqVO.getName(), pageReqVO.getCode(), pageReqVO.getPageNo(), pageReqVO.getPageSize());
        PageResult<WmsProjectDO> pageResult = projectService.getMyProjectPage(pageReqVO);
        log.info("【我的项目】查询结果 - 总数: {}", pageResult.getTotal());
        PageResult<WmsProjectRespVO> respPageResult = BeanUtils.toBean(pageResult, WmsProjectRespVO.class);
        fillUserNicknames(respPageResult.getList());
        return success(respPageResult);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出项目 Excel")
    @PreAuthorize("@ss.hasPermission('wms:project:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProjectExcel(@Valid WmsProjectPageReqVO pageReqVO, HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WmsProjectDO> list = projectService.getProjectPage(pageReqVO).getList();
        List<WmsProjectRespVO> respList = BeanUtils.toBean(list, WmsProjectRespVO.class);
        fillUserNicknames(respList);
        ExcelUtils.write(response, "项目.xls", "数据", WmsProjectRespVO.class, respList);
    }

    private void fillUserNicknames(List<WmsProjectRespVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<WmsProjectRespVO> filteredList = CollectionUtils.filterList(list, item -> item != null);
        if (filteredList.isEmpty()) {
            return;
        }
        Set<Long> userIds = CollectionUtils.convertSet(filteredList, item -> Convert.toLong(item.getCreator(), null))
                .stream().filter(v -> v != null && v > 0).collect(java.util.stream.Collectors.toSet());
        userIds.addAll(CollectionUtils.convertSet(filteredList, item -> Convert.toLong(item.getUpdater(), null))
                .stream().filter(v -> v != null && v > 0).collect(java.util.stream.Collectors.toSet()));
        if (userIds.isEmpty()) {
            filteredList.forEach(item -> {
                item.setCreatorName(item.getCreator());
                item.setUpdaterName(item.getUpdater());
            });
            return;
        }
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        filteredList.forEach(item -> {
            Long creatorId = Convert.toLong(item.getCreator(), null);
            if (creatorId != null) {
                AdminUserRespDTO user = userMap.get(creatorId);
                item.setCreatorName(user != null ? user.getNickname() : item.getCreator());
            } else {
                item.setCreatorName(item.getCreator());
            }
            Long updaterId = Convert.toLong(item.getUpdater(), null);
            if (updaterId != null) {
                AdminUserRespDTO user = userMap.get(updaterId);
                item.setUpdaterName(user != null ? user.getNickname() : item.getUpdater());
            } else {
                item.setUpdaterName(item.getUpdater());
            }
        });
    }

}


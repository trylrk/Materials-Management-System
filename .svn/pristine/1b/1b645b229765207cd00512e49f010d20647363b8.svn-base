package cn.iocoder.yudao.module.wms.controller.admin.projectout;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.wms.controller.admin.product.vo.WmsProductPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.product.vo.WmsProductRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutItemRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutReviewReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.projectout.WmsProjectOutDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.projectout.WmsProjectOutItemDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import cn.iocoder.yudao.module.wms.dal.mysql.material.WmsMaterialMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.product.WmsProductMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.project.WmsProjectMapper;
import cn.iocoder.yudao.module.wms.dal.mysql.unit.WmsUnitMapper;
import cn.iocoder.yudao.module.wms.enums.projectout.WmsProjectOutItemTypeEnum;
import cn.iocoder.yudao.module.wms.service.product.WmsProductService;
import cn.iocoder.yudao.module.wms.service.projectout.WmsProjectOutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 项目出库")
@RestController
@RequestMapping("/wms/project-out")
@Validated
public class WmsProjectOutController {
    @Resource
    private WmsProductService productService;

    @Resource
    private WmsProjectOutService projectOutService;
    @Resource
    private WmsProjectMapper projectMapper;
    @Resource
    private WmsProductMapper productMapper;
    @Resource
    private WmsMaterialMapper materialMapper;
    @Resource
    private WmsUnitMapper unitMapper;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建项目出库")
    @PreAuthorize("@ss.hasPermission('wms:projectOut:submit')or @ss.hasPermission('wms:project:my-project:submit')")
    public CommonResult<Long> createProjectOut(@Valid @RequestBody WmsProjectOutSaveReqVO createReqVO) {
        return success(projectOutService.createProjectOut(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新项目出库")
    @PreAuthorize("@ss.hasPermission('wms:projectOut:update')")
    public CommonResult<Boolean> updateProjectOut(@Valid @RequestBody WmsProjectOutSaveReqVO updateReqVO) {
        projectOutService.updateProjectOut(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除项目出库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:projectOut:delete')")
    public CommonResult<Boolean> deleteProjectOut(@RequestParam("id") Long id) {
        projectOutService.deleteProjectOut(id);
        return success(true);
    }

    @PutMapping("/submit")
    @Operation(summary = "提交项目出库审核")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:projectOut:submit')or @ss.hasPermission('wms:project:my-project:submit')or @ss.hasPermission('wms:projectOut:update')")
    public CommonResult<Boolean> submitProjectOut(@RequestParam("id") Long id) {
        projectOutService.submitProjectOut(id);
        return success(true);
    }

    @PutMapping("/approve")
    @Operation(summary = "审核通过项目出库")
    @PreAuthorize("@ss.hasPermission('wms:projectOut:approve')")
    public CommonResult<Boolean> approveProjectOut(@Valid @RequestBody WmsProjectOutReviewReqVO reviewReqVO) {
        projectOutService.approveProjectOut(reviewReqVO);
        return success(true);
    }

    @PutMapping("/reject")
    @Operation(summary = "驳回项目出库")
    @PreAuthorize("@ss.hasPermission('wms:projectOut:reject')")
    public CommonResult<Boolean> rejectProjectOut(@Valid @RequestBody WmsProjectOutReviewReqVO reviewReqVO) {
        projectOutService.rejectProjectOut(reviewReqVO);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得项目出库详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('wms:projectOutDetail:query-full')or@ss.hasPermission('wms:projectOut:update') ")
    public CommonResult<WmsProjectOutRespVO> getProjectOut(@RequestParam("id") Long id) {
        WmsProjectOutDO projectOut = projectOutService.getProjectOut(id);
        if (projectOut == null) {
            return success(null);
        }

        WmsProjectOutRespVO respVO = BeanUtils.toBean(projectOut, WmsProjectOutRespVO.class);
        fillItems(respVO);
        fillProjectInfo(Collections.singletonList(respVO));
        fillUserNames(Collections.singletonList(respVO));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得项目出库分页")
    @PreAuthorize("@ss.hasPermission('wms:projectOut:query')")
    public CommonResult<PageResult<WmsProjectOutRespVO>> getProjectOutPage(@Valid WmsProjectOutPageReqVO pageReqVO) {
        PageResult<WmsProjectOutDO> pageResult = projectOutService.getProjectOutReviewPage(pageReqVO);
        List<WmsProjectOutRespVO> list = pageResult.getList().stream()
                .map(item -> BeanUtils.toBean(item, WmsProjectOutRespVO.class))
                .collect(Collectors.toList());
        list.forEach(this::fillItems);
        fillProjectInfo(list);
        fillUserNames(list);
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/my-page")
    @Operation(summary = "获得我的项目出库明细分页")
    @PreAuthorize("@ss.hasPermission('wms:projectOutDetail:query')")
    public CommonResult<PageResult<WmsProjectOutRespVO>> getMyProjectOutPage(@Valid WmsProjectOutPageReqVO pageReqVO) {
        PageResult<WmsProjectOutDO> pageResult = projectOutService.getMyProjectOutDetailPage(pageReqVO);
        List<WmsProjectOutRespVO> list = pageResult.getList().stream()
                .map(item -> BeanUtils.toBean(item, WmsProjectOutRespVO.class))
                .collect(Collectors.toList());
        list.forEach(this::fillItems);
        fillProjectInfo(list);
        fillUserNames(list);
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/list-by-project0")
    @Operation(summary = "获得指定项目下的项目出库列表")
    @Parameter(name = "projectId", description = "项目ID", required = true)
//    @PreAuthorize("@ss.hasPermission('wms:projectOut:query')")
    public CommonResult<PageResult<WmsProjectOutRespVO>> getProjectOutListByProject(@Valid WmsProjectOutPageReqVO pageReqVO) {
        if (pageReqVO.getProjectId() == null) {
            return success(PageResult.empty());
        }
        PageResult<WmsProjectOutDO> pageResult = projectOutService.getProjectOutPage(pageReqVO);
        List<WmsProjectOutDO> list = pageResult.getList();
        List<WmsProjectOutRespVO> respList = list.stream()
                .map(item -> BeanUtils.toBean(item, WmsProjectOutRespVO.class))
                .collect(Collectors.toList());
        respList.forEach(this::fillItems);
        fillProjectInfo(respList);
        fillUserNames(respList);
        return success(new PageResult<>(respList, pageResult.getTotal()));
    }
    @GetMapping("/list-by-project")
    @Operation(summary = "根据项目ID获得产品库存列表")
    @PreAuthorize("@ss.hasPermission('wms:projectOut:query')or @ss.hasPermission('wms:project:my-project:submit') or @ss.hasPermission('wms:projectOut:update')")
    public CommonResult<PageResult<WmsProductRespVO>> getProductStockListByProject(@Valid WmsProductPageReqVO pageReqVO) {
        PageResult<WmsProductRespVO> pageResult = productService.getProductPageByProject(pageReqVO);
        fillCreatorAndUpdaterNames(pageResult.getList());
        return success(pageResult);
    }


    private void fillItems(WmsProjectOutRespVO respVO) {
        List<WmsProjectOutItemDO> itemList = projectOutService.getProjectOutItemList(respVO.getId());
        if (CollUtil.isEmpty(itemList)) {
            respVO.setItems(Collections.emptyList());
            return;
        }

        Set<Long> productIds = new HashSet<>();
        Set<Long> materialIds = new HashSet<>();
        itemList.forEach(item -> {
            if (WmsProjectOutItemTypeEnum.PRODUCT.getType().equals(item.getItemType())) {
                productIds.add(item.getItemId());
            } else if (WmsProjectOutItemTypeEnum.MATERIAL.getType().equals(item.getItemType())) {
                materialIds.add(item.getItemId());
            }
        });

        Map<Long, WmsProductDO> productMap = CollUtil.isEmpty(productIds) ? Collections.emptyMap()
                : CollectionUtils.convertMap(productMapper.selectBatchIds(productIds), WmsProductDO::getId);
        Map<Long, WmsMaterialDO> materialMap = CollUtil.isEmpty(materialIds) ? Collections.emptyMap()
                : CollectionUtils.convertMap(materialMapper.selectBatchIds(materialIds), WmsMaterialDO::getId);

        Set<Long> unitIds = new HashSet<>();
        productMap.values().forEach(product -> {
            if (product.getUnitId() != null) {
                unitIds.add(product.getUnitId());
            }
        });
        materialMap.values().forEach(material -> {
            if (material.getUnitId() != null) {
                unitIds.add(material.getUnitId());
            }
        });
        Map<Long, WmsUnitDO> unitMap = CollUtil.isEmpty(unitIds) ? Collections.emptyMap()
                : CollectionUtils.convertMap(unitMapper.selectBatchIds(unitIds), WmsUnitDO::getId);

        List<WmsProjectOutItemRespVO> respList = new ArrayList<>(itemList.size());
        for (WmsProjectOutItemDO item : itemList) {
            WmsProjectOutItemRespVO itemRespVO = BeanUtils.toBean(item, WmsProjectOutItemRespVO.class);
            if (WmsProjectOutItemTypeEnum.PRODUCT.getType().equals(item.getItemType())) {
                WmsProductDO product = productMap.get(item.getItemId());
                if (product != null) {
                    itemRespVO.setItemName(product.getName());
                    itemRespVO.setItemSpec1(product.getSpec1());
                    itemRespVO.setItemSpec2(product.getSpec2());
                    itemRespVO.setItemSpec3(product.getSpec3());
                    WmsUnitDO unit = unitMap.get(product.getUnitId());
                    itemRespVO.setItemUnitName(unit != null ? unit.getName() : null);
                }
            } else if (WmsProjectOutItemTypeEnum.MATERIAL.getType().equals(item.getItemType())) {
                WmsMaterialDO material = materialMap.get(item.getItemId());
                if (material != null) {
                    itemRespVO.setItemName(material.getName());
                    itemRespVO.setItemSpec1(material.getSpec1());
                    itemRespVO.setItemSpec2(material.getSpec2());
                    itemRespVO.setItemSpec3(material.getSpec3());
                    WmsUnitDO unit = unitMap.get(material.getUnitId());
                    itemRespVO.setItemUnitName(unit != null ? unit.getName() : null);
                }
            }
            respList.add(itemRespVO);
        }
        respVO.setItems(respList);
    }

    private void fillProjectInfo(List<WmsProjectOutRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Set<Long> projectIds = list.stream().map(WmsProjectOutRespVO::getProjectId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());
        if (CollUtil.isEmpty(projectIds)) {
            return;
        }
        Map<Long, WmsProjectDO> projectMap = CollectionUtils.convertMap(projectMapper.selectBatchIds(projectIds), WmsProjectDO::getId);
        list.forEach(item -> {
            WmsProjectDO project = projectMap.get(item.getProjectId());
            if (project != null) {
                item.setProjectName(project.getName());
                item.setProjectCode(project.getCode());
            }
        });
    }

    private void fillUserNames(List<WmsProjectOutRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Set<Long> userIds = new HashSet<>();
        list.forEach(item -> {
            if (StrUtil.isNotBlank(item.getCreator()) && StrUtil.isNumeric(item.getCreator())) {
                userIds.add(Long.parseLong(item.getCreator()));
            }
            if (StrUtil.isNotBlank(item.getUpdater()) && StrUtil.isNumeric(item.getUpdater())) {
                userIds.add(Long.parseLong(item.getUpdater()));
            }
            if (item.getReviewerId() != null) {
                userIds.add(item.getReviewerId());
            }
        });
        if (CollUtil.isEmpty(userIds)) {
            return;
        }

        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        list.forEach(item -> {
            if (StrUtil.isNotBlank(item.getCreator()) && StrUtil.isNumeric(item.getCreator())) {
                AdminUserRespDTO user = userMap.get(Long.parseLong(item.getCreator()));
                item.setCreatorName(user != null ? user.getNickname() : null);
            }
            if (StrUtil.isNotBlank(item.getUpdater()) && StrUtil.isNumeric(item.getUpdater())) {
                AdminUserRespDTO user = userMap.get(Long.parseLong(item.getUpdater()));
                item.setUpdaterName(user != null ? user.getNickname() : null);
            }
            if (item.getReviewerId() != null) {
                AdminUserRespDTO reviewer = userMap.get(item.getReviewerId());
                if (reviewer != null) {
                    item.setReviewerName(reviewer.getNickname());
                }
            }
        });
    }
    private void fillCreatorAndUpdaterNames(List<WmsProductRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }

        Set<Long> creatorIds = list.stream()
                .map(WmsProductRespVO::getCreator)
                .filter(id -> id != null && !id.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());

        Set<Long> updaterIds = list.stream()
                .map(WmsProductRespVO::getUpdater)
                .filter(id -> id != null && !id.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());

        Set<Long> allUserIds = new java.util.HashSet<>();
        allUserIds.addAll(creatorIds);
        allUserIds.addAll(updaterIds);

        if (CollUtil.isNotEmpty(allUserIds)) {
            Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(allUserIds);
            for (WmsProductRespVO vo : list) {
                if (vo.getCreator() != null && !vo.getCreator().isEmpty()) {
                    Long creatorId = Long.parseLong(vo.getCreator());
                    AdminUserRespDTO creator = userMap.get(creatorId);
                    vo.setCreatorName(creator != null ? creator.getNickname() : null);
                }
                if (vo.getUpdater() != null && !vo.getUpdater().isEmpty()) {
                    Long updaterId = Long.parseLong(vo.getUpdater());
                    AdminUserRespDTO updater = userMap.get(updaterId);
                    vo.setUpdaterName(updater != null ? updater.getNickname() : null);
                }
            }
        }
    }

}

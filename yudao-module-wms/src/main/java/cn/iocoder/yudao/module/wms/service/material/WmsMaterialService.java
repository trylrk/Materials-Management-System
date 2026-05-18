package cn.iocoder.yudao.module.wms.service.material;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.*;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 材料 Service 接口
 *
 * @author 华鼎物资管理
 */
public interface WmsMaterialService {

    /**
     * 创建材料
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMaterial(@Valid WmsMaterialSaveReqVO createReqVO);

    /**
     * 更新材料
     *
     * @param updateReqVO 更新信息
     */
    void updateMaterial(@Valid WmsMaterialSaveReqVO updateReqVO);

    /**
     * 删除材料
     *
     * @param id 编号
     */
    void deleteMaterial(Long id);

    /**
     * 批量删除材料
     *
     * @param ids 编号列表
     */
    void batchDeleteMaterial(List<Long> ids);

    /**
     * 获得材料
     *
     * @param id 编号
     * @return 材料
     */
    WmsMaterialRespVO getMaterial(Long id);

    /**
     * 获得材料分页
     *
     * @param pageReqVO 分页查询
     * @return 材料分页
     */
    PageResult<WmsMaterialRespVO> getMaterialPage(WmsMaterialPageReqVO pageReqVO);

    /**
     * 获得材料精简列表（启用状态）
     */
    List<WmsMaterialSimpleRespVO> getMaterialSimpleList();

    WmsMaterialImportRespVO importMaterialList(List<WmsMaterialImportExcelVO> importMaterials, Boolean updateSupport);

    /**
     * 更新材料状态
     *
     * @param id 编号
     * @param status 状态
     */
    void updateMaterialStatus(Long id, Integer status);

    /**
     * 批量更新材料状态
     *
     * @param ids 编列表
     * @param status 状态
     */
    void batchUpdateMaterialStatus(List<Long> ids, Integer status);

    /**
     * 增加材料库存
     */
    void addMaterialStock(Long materialId, java.math.BigDecimal qty, String bizType, Long bizId, String bizNo);

    /**
     * 扣减材料库存
     */
    void reduceMaterialStock(Long materialId, java.math.BigDecimal qty, String bizType, Long bizId, String bizNo);

}

package cn.iocoder.yudao.module.wms.service.materialin;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.materialin.vo.MaterialInPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialin.vo.MaterialInSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialin.WmsMaterialInDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialin.WmsMaterialInItemDO;

import java.util.List;

/**
 * 材料入库 Service 接口
 *
 * @author Antigravity
 */
public interface WmsMaterialInService {

    /**
     * 创建材料入库单（草稿）
     */
    Long createMaterialIn(MaterialInSaveReqVO createReqVO);

    /**
     * 更新材料入库单（草稿）
     */
    void updateMaterialIn(MaterialInSaveReqVO updateReqVO);

    /**
     * 删除材料入库单（限草稿状态）
     */
    void deleteMaterialIn(Long id);

    /**
     * 确认材料入库单
     */
    void confirmMaterialIn(Long id);

    /**
     * 作废材料入库单
     */
    void cancelMaterialIn(Long id);

    /**
     * 批量删除材料入库单
     */
    void batchDeleteMaterialIn(List<Long> ids);

    /**
     * 批量确认材料入库单
     */
    void batchConfirmMaterialIn(List<Long> ids);

    /**
     * 批量作废材料入库单
     */
    void batchCancelMaterialIn(List<Long> ids);

    /**
     * 获得材料入库单
     */
    WmsMaterialInDO getMaterialIn(Long id);

    /**
     * 获得材料入库明细列表
     */
    List<WmsMaterialInItemDO> getMaterialInItemList(Long inId);

    /**
     * 获得材料入库分页
     */
    PageResult<WmsMaterialInDO> getMaterialInPage(MaterialInPageReqVO pageReqVO);

}

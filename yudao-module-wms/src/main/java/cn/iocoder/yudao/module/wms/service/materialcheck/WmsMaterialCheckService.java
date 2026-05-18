package cn.iocoder.yudao.module.wms.service.materialcheck;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo.WmsMaterialCheckPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo.WmsMaterialCheckSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck.WmsMaterialCheckDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck.WmsMaterialCheckItemDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 材料盘点 Service 接口
 *
 * @author Antigravity
 */
public interface WmsMaterialCheckService {

    /**
     * 创建材料盘点单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMaterialCheck(@Valid WmsMaterialCheckSaveReqVO createReqVO);

    /**
     * 更新材料盘点单
     *
     * @param updateReqVO 更新信息
     */
    void updateMaterialCheck(@Valid WmsMaterialCheckSaveReqVO updateReqVO);

    /**
     * 删除材料盘点单
     *
     * @param id 编号
     */
    void deleteMaterialCheck(Long id);

    /**
     * 确认材料盘点单
     *
     * @param id 编号
     */
    void confirmMaterialCheck(Long id);

    /**
     * 作废材料盘点单
     *
     * @param id 编号
     */
    void cancelMaterialCheck(Long id);

    /**
     * 获得材料盘点单
     *
     * @param id 编号
     * @return 材料盘点单
     */
    WmsMaterialCheckDO getMaterialCheck(Long id);

    /**
     * 获得材料盘点明细列表
     *
     * @param checkId 盘点单ID
     * @return 材料盘点明细列表
     */
    List<WmsMaterialCheckItemDO> getMaterialCheckItemList(Long checkId);

    /**
     * 获得材料盘点单分页
     *
     * @param pageReqVO 分页查询
     * @return 材料盘点单分页
     */
    PageResult<WmsMaterialCheckDO> getMaterialCheckPage(WmsMaterialCheckPageReqVO pageReqVO);

}

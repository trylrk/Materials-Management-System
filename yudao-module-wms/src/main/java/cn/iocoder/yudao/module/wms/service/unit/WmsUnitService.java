package cn.iocoder.yudao.module.wms.service.unit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;

import java.util.List;

public interface WmsUnitService {

    Long createUnit(WmsUnitSaveReqVO createReqVO);

    void updateUnit(WmsUnitSaveReqVO updateReqVO);

    void deleteUnit(Long id);

    void updateUnitStatus(Long id, Integer status);

    WmsUnitDO getUnit(Long id);

    PageResult<WmsUnitDO> getUnitPage(WmsUnitPageReqVO pageReqVO);

    List<WmsUnitRespVO> getUnitSimpleList();

}

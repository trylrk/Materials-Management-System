package cn.iocoder.yudao.module.wms.service.projectout;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutReviewReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.projectout.WmsProjectOutDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.projectout.WmsProjectOutItemDO;

import java.util.List;

public interface WmsProjectOutService {

    Long createProjectOut(WmsProjectOutSaveReqVO createReqVO);

    void updateProjectOut(WmsProjectOutSaveReqVO updateReqVO);

    void deleteProjectOut(Long id);

    void submitProjectOut(Long id);

    void approveProjectOut(WmsProjectOutReviewReqVO reviewReqVO);

    void rejectProjectOut(WmsProjectOutReviewReqVO reviewReqVO);

    WmsProjectOutDO getProjectOut(Long id);

    List<WmsProjectOutItemDO> getProjectOutItemList(Long outId);

    PageResult<WmsProjectOutDO> getProjectOutReviewPage(WmsProjectOutPageReqVO pageReqVO);

    PageResult<WmsProjectOutDO> getProjectOutPage(WmsProjectOutPageReqVO pageReqVO);

    PageResult<WmsProjectOutDO> getMyProjectOutDetailPage(WmsProjectOutPageReqVO pageReqVO);

    PageResult<WmsProjectOutDO> getMyProjectOutPage(WmsProjectOutPageReqVO pageReqVO);

    List<WmsProjectOutDO> getProjectOutListByProjectId(Long projectId);

}

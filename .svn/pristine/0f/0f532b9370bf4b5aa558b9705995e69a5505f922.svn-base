package cn.iocoder.yudao.module.wms.service.project;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectSimpleRespVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;

import java.util.List;

public interface WmsProjectService {

    Long createProject(WmsProjectSaveReqVO createReqVO);

    void updateProject(WmsProjectSaveReqVO updateReqVO);

    void deleteProject(Long id);

    void finishProject(Long id);

    WmsProjectDO getProject(Long id);

    PageResult<WmsProjectDO> getProjectPage(WmsProjectPageReqVO pageReqVO);

    List<WmsProjectSimpleRespVO> getProjectSimpleList();

    PageResult<WmsProjectDO> getMyProjectPage(WmsProjectPageReqVO pageReqVO);

}

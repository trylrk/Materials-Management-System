package cn.iocoder.yudao.module.wms.dal.mysql.productcheck;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.WmsProductCheckPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.productcheck.WmsProductCheckDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WmsProductCheckMapper extends BaseMapperX<WmsProductCheckDO> {

    default PageResult<WmsProductCheckDO> selectPage(WmsProductCheckPageReqVO pageReqVO) {
        LambdaQueryWrapperX<WmsProductCheckDO> queryWrapper = new LambdaQueryWrapperX<WmsProductCheckDO>()
                .likeIfPresent(WmsProductCheckDO::getCheckNo, pageReqVO.getCheckNo())
                .eqIfPresent(WmsProductCheckDO::getBizStatus, pageReqVO.getBizStatus())
                .eqIfPresent(WmsProductCheckDO::getStatus, pageReqVO.getStatus())
                .eqIfPresent(WmsProductCheckDO::getProjectId, pageReqVO.getProjectId())
                .betweenIfPresent(WmsProductCheckDO::getCheckDate, pageReqVO.getCheckDate())
                .orderByDesc(WmsProductCheckDO::getId);

        return selectPage(pageReqVO, queryWrapper);
    }

    default WmsProductCheckDO selectByCheckNo(String checkNo) {
        return selectOne(WmsProductCheckDO::getCheckNo, checkNo);
    }

}

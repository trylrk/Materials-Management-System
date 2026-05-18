package cn.iocoder.yudao.module.wms.dal.mysql.unit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.unit.vo.WmsUnitPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.unit.WmsUnitDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WmsUnitMapper extends BaseMapperX<WmsUnitDO> {

    default PageResult<WmsUnitDO> selectPage(WmsUnitPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsUnitDO>()
                .likeIfPresent(WmsUnitDO::getName, reqVO.getName())
                .eqIfPresent(WmsUnitDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WmsUnitDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WmsUnitDO::getId));
    }

    default WmsUnitDO selectByName(String name) {
        return selectOne(WmsUnitDO::getName, name);
    }

    default WmsUnitDO selectByShortName(String shortName) {
        return selectOne(WmsUnitDO::getShortName, shortName);
    }

    default java.util.List<WmsUnitDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<WmsUnitDO>()
                .eqIfPresent(WmsUnitDO::getStatus, status)
                .orderByAsc(WmsUnitDO::getSort));
    }

}

package cn.iocoder.yudao.module.wms.dal.mysql.product;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.product.vo.WmsProductPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface WmsProductMapper extends BaseMapperX<WmsProductDO> {

    default PageResult<WmsProductDO> selectPage(WmsProductPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsProductDO>()
                .likeIfPresent(WmsProductDO::getName, reqVO.getName())
                .eqIfPresent(WmsProductDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(WmsProductDO::getStatus, reqVO.getStatus())
                .orderByDesc(WmsProductDO::getId));
    }

    default PageResult<WmsProductDO> selectPageByIds(WmsProductPageReqVO reqVO, Collection<Long> productIds) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsProductDO>()
                .inIfPresent(WmsProductDO::getId, productIds)
                .likeIfPresent(WmsProductDO::getName, reqVO.getName())
                .eqIfPresent(WmsProductDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(WmsProductDO::getStatus, reqVO.getStatus())
                .orderByDesc(WmsProductDO::getId));
    }

    default WmsProductDO selectByName(String name) {
        return selectOne(WmsProductDO::getName, name);
    }

    default List<WmsProductDO> selectListByUnitId(Long unitId) {
        return selectList(WmsProductDO::getUnitId, unitId);
    }

    default List<WmsProductDO> selectListByStatus(Integer status) {
        return selectList(WmsProductDO::getStatus, status);
    }

}

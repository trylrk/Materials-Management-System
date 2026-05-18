package cn.iocoder.yudao.module.wms.dal.mysql.productin;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.productin.WmsProductInDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.ArrayList;
import java.util.List;

@Mapper
public interface WmsProductInMapper extends BaseMapperX<WmsProductInDO> {

    default PageResult<WmsProductInDO> selectPage(WmsProductInPageReqVO pageReqVO) {
        LambdaQueryWrapperX<WmsProductInDO> queryWrapper = new LambdaQueryWrapperX<WmsProductInDO>()
                .likeIfPresent(WmsProductInDO::getInNo, pageReqVO.getInNo())
                .eqIfPresent(WmsProductInDO::getInType, pageReqVO.getInType())
                .eqIfPresent(WmsProductInDO::getStatus, pageReqVO.getStatus())
                .betweenIfPresent(WmsProductInDO::getInTime, pageReqVO.getInTime())
                .orderByDesc(WmsProductInDO::getId);

        return selectPage(pageReqVO, queryWrapper);
    }

    default PageResult<WmsProductInDO> selectPageByIds(WmsProductInPageReqVO pageReqVO, List<Long> ids) {
        if (ids.isEmpty()) {
            return new PageResult<>(new ArrayList<>(), 0L);
        }
        LambdaQueryWrapperX<WmsProductInDO> queryWrapper = new LambdaQueryWrapperX<WmsProductInDO>()
                .likeIfPresent(WmsProductInDO::getInNo, pageReqVO.getInNo())
                .eqIfPresent(WmsProductInDO::getInType, pageReqVO.getInType())
                .eqIfPresent(WmsProductInDO::getStatus, pageReqVO.getStatus())
                .betweenIfPresent(WmsProductInDO::getInTime, pageReqVO.getInTime())
                .in(WmsProductInDO::getId, ids)
                .orderByDesc(WmsProductInDO::getId);

        return selectPage(pageReqVO, queryWrapper);
    }

    default WmsProductInDO selectByInNo(String inNo) {
        return selectOne(WmsProductInDO::getInNo, inNo);
    }

    @Select("SELECT MAX(CAST(SUBSTRING(in_no, 11) AS UNSIGNED)) FROM zn_wms_product_in WHERE in_no LIKE CONCAT('IN', #{date}, '%') AND tenant_id = #{tenantId}")
    Integer selectMaxSequenceByDate(@Param("date") String date, @Param("tenantId") Long tenantId);
}

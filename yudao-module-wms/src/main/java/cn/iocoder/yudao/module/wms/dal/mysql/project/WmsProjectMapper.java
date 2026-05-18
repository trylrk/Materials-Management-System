package cn.iocoder.yudao.module.wms.dal.mysql.project;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WmsProjectMapper extends BaseMapperX<WmsProjectDO> {

    default PageResult<WmsProjectDO> selectPage(WmsProjectPageReqVO reqVO) {
        LambdaQueryWrapperX<WmsProjectDO> wrapper = new LambdaQueryWrapperX<>();
        
        boolean hasName = hasText(reqVO.getName());
        boolean hasCode = hasText(reqVO.getCode());
        
        if (hasName && hasCode) {
            wrapper.and(w -> w
                .like(WmsProjectDO::getName, reqVO.getName())
                .or()
                .like(WmsProjectDO::getCode, reqVO.getCode())
            );
        } else if (hasName) {
            wrapper.like(WmsProjectDO::getName, reqVO.getName());
        } else if (hasCode) {
            wrapper.like(WmsProjectDO::getCode, reqVO.getCode());
        }
        
        wrapper.likeIfPresent(WmsProjectDO::getManagerName, reqVO.getManagerName());
        wrapper.eqIfPresent(WmsProjectDO::getProjectStatus, reqVO.getProjectStatus());
        wrapper.betweenIfPresent(WmsProjectDO::getStartTime, reqVO.getStartTime());
        wrapper.betweenIfPresent(WmsProjectDO::getEndTime, reqVO.getEndTime());
        wrapper.orderByDesc(WmsProjectDO::getId);
        return selectPage(reqVO, wrapper);
    }
    
    private boolean hasText(String str) {
        return str != null && !str.trim().isEmpty();
    }

    default WmsProjectDO selectByName(String name) {
        return selectOne(WmsProjectDO::getName, name);
    }

    default WmsProjectDO selectByCode(String code) {
        return selectOne(WmsProjectDO::getCode, code);
    }

    default List<WmsProjectDO> selectListByStatus(Integer status) {
        return selectList(WmsProjectDO::getStatus, status);
    }

    default List<WmsProjectDO> selectListByManagerId(Long managerId) {
        return selectList(new LambdaQueryWrapperX<WmsProjectDO>()
                .eqIfPresent(WmsProjectDO::getManagerId, managerId)
                .orderByDesc(WmsProjectDO::getId));
    }

    default PageResult<WmsProjectDO> selectMyProjectPage(WmsProjectPageReqVO reqVO, Long managerId) {
        LambdaQueryWrapperX<WmsProjectDO> wrapper = new LambdaQueryWrapperX<>();
        wrapper.eqIfPresent(WmsProjectDO::getManagerId, managerId);
        
        boolean hasName = hasText(reqVO.getName());
        boolean hasCode = hasText(reqVO.getCode());
        
        if (hasName && hasCode) {
            wrapper.and(w -> w
                .like(WmsProjectDO::getName, reqVO.getName())
                .or()
                .like(WmsProjectDO::getCode, reqVO.getCode())
            );
        } else if (hasName) {
            wrapper.like(WmsProjectDO::getName, reqVO.getName());
        } else if (hasCode) {
            wrapper.like(WmsProjectDO::getCode, reqVO.getCode());
        }
        
        wrapper.likeIfPresent(WmsProjectDO::getManagerName, reqVO.getManagerName());
        wrapper.eqIfPresent(WmsProjectDO::getProjectStatus, reqVO.getProjectStatus());
        wrapper.betweenIfPresent(WmsProjectDO::getStartTime, reqVO.getStartTime());
        wrapper.betweenIfPresent(WmsProjectDO::getEndTime, reqVO.getEndTime());
        wrapper.orderByDesc(WmsProjectDO::getId);
        return selectPage(reqVO, wrapper);
    }

}

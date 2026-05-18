package cn.iocoder.yudao.module.wms.dal.mysql.stockrecord;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.stockrecord.WmsStockRecordDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存流水 Mapper
 *
 * @author Antigravity
 */
@Mapper
public interface WmsStockRecordMapper extends BaseMapperX<WmsStockRecordDO> {

}

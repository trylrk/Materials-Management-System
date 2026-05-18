package cn.iocoder.yudao.module.wms.service.stockrecord;

import cn.iocoder.yudao.module.wms.dal.dataobject.stockrecord.WmsStockRecordDO;
import cn.iocoder.yudao.module.wms.dal.mysql.stockrecord.WmsStockRecordMapper;
import cn.iocoder.yudao.module.wms.service.stockrecord.dto.WmsStockRecordCreateReqDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import jakarta.annotation.Resource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存流水 Service 实现类
 *
 * @author Antigravity
 */
@Service
@Validated
public class WmsStockRecordServiceImpl implements WmsStockRecordService {

    @Resource
    private WmsStockRecordMapper stockRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createStockRecord(WmsStockRecordCreateReqDTO createReqDTO) {
        WmsStockRecordDO record = new WmsStockRecordDO();
        record.setItemType(createReqDTO.getItemType());
        record.setItemId(createReqDTO.getItemId());
        // 默认项目ID为0
        record.setProjectId(createReqDTO.getProjectId() != null ? createReqDTO.getProjectId() : 0L);
        record.setChangeQty(createReqDTO.getChangeQty() != null ? createReqDTO.getChangeQty() : BigDecimal.ZERO);
        record.setBeforeQty(createReqDTO.getBeforeQty() != null ? createReqDTO.getBeforeQty() : BigDecimal.ZERO);
        // 自动计算变更后数量
        record.setAfterQty(record.getBeforeQty().add(record.getChangeQty()));
        record.setBizType(createReqDTO.getBizType());
        record.setBizId(createReqDTO.getBizId());
        record.setBizNo(createReqDTO.getBizNo());
        record.setRemark(createReqDTO.getRemark());
        // 默认发生时间为当前时间
        record.setOccurTime(createReqDTO.getOccurTime() != null ? createReqDTO.getOccurTime() : LocalDateTime.now());
        record.setStatus(1);

        stockRecordMapper.insert(record);
    }
}

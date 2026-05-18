package cn.iocoder.yudao.module.wms.controller.admin.tools.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class ToolsImportRespVO {

    private List<String> createNames;

    private List<String> updateNames;

    private Map<String, String> failureNames;
}

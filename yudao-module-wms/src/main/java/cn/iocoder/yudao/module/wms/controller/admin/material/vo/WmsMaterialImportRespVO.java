package cn.iocoder.yudao.module.wms.controller.admin.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 材料 Excel 导入 Response VO")
@Data
@Builder
public class WmsMaterialImportRespVO {

    @Schema(description = "新增成功的材料名称")
    private List<String> createMaterialNames;

    @Schema(description = "更新成功的材料名称")
    private List<String> updateMaterialNames;

    @Schema(description = "导入失败的材料集合，key 为材料名称，value 为失败原因")
    private Map<String, String> failureMaterialNames;

}

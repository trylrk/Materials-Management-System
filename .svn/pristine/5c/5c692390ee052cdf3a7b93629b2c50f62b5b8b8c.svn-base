package cn.iocoder.yudao.module.wms.framework;

import cn.iocoder.yudao.framework.datapermission.core.annotation.DataPermission;
import cn.iocoder.yudao.framework.datapermission.core.rule.dept.DeptDataPermissionRule;
import cn.iocoder.yudao.framework.datapermission.core.rule.dept.DeptDataPermissionRuleCustomizer;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolsDO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class WmsDataPermissionConfiguration {

    @Bean
    public DeptDataPermissionRuleCustomizer wmsDataPermissionRuleCustomizer() {
        return rule -> {
            rule.addUserColumn(ToolsDO.class, "creator");
        };
    }
}
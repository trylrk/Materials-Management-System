package cn.iocoder.yudao.module.system.controller.admin.settings.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理后台 - 系统设置更新 Request VO")
public class SystemSettingsSaveReqVO {

    @JsonProperty("systemName")
    @Schema(description = "系统名称", example = "芋道管理系统")
    private String systemName;

    @JsonProperty("logoUrl")
    @Schema(description = "系统 Logo 地址", example = "https://www.iocoder.cn/logo.png")
    private String logoUrl;

    @JsonProperty("loginBoxImgUrl")
    @Schema(description = "登录页左侧图片地址", example = "https://www.iocoder.cn/login-box.png")
    private String loginBoxImgUrl;

    @JsonProperty("loginBgImgUrl")
    @Schema(description = "登录页背景图地址", example = "https://www.iocoder.cn/login-bg.png")
    private String loginBgImgUrl;

}

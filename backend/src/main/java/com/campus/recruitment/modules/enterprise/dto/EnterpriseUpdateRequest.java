package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "企业信息更新请求")
public class EnterpriseUpdateRequest {
    @Schema(description = "企业名称")
    private String companyName;

    @Schema(description = "企业类型")
    private String companyType;

    @Schema(description = "所属行业")
    private String industry;

    @Schema(description = "企业规模")
    private String companySize;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "企业网站")
    private String website;

    @Schema(description = "企业简介")
    private String description;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人电话")
    private String contactPhone;
}

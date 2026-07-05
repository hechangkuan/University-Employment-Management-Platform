package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "企业信息视图")
public class EnterpriseProfileVO {
    @Schema(description = "企业ID")
    private Long enterpriseId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "公司名称")
    private String companyName;

    @Schema(description = "统一社会信用代码")
    private String creditCode;

    @Schema(description = "公司类型")
    private String companyType;

    @Schema(description = "所属行业")
    private String industry;

    @Schema(description = "公司规模")
    private String companySize;

    @Schema(description = "所在省份")
    private String province;

    @Schema(description = "所在城市")
    private String city;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "公司网址")
    private String website;

    @Schema(description = "公司简介")
    private String description;

    @Schema(description = "公司Logo")
    private String logo;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人电话")
    private String contactPhone;

    @Schema(description = "审核状态 0-待审核 1-已通过 2-已驳回")
    private Integer auditStatus;
}

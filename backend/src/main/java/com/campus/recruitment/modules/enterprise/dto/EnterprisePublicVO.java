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
@Schema(description = "企业公开信息视图")
public class EnterprisePublicVO {
    @Schema(description = "企业ID")
    private Long enterpriseId;

    @Schema(description = "公司名称")
    private String companyName;

    @Schema(description = "公司类型")
    private String companyType;

    @Schema(description = "所属行业")
    private String industry;

    @Schema(description = "公司规模")
    private String companySize;

    @Schema(description = "所在城市")
    private String city;

    @Schema(description = "公司网址")
    private String website;

    @Schema(description = "公司简介")
    private String description;

    @Schema(description = "公司Logo")
    private String logo;

    @Schema(description = "在招职位数")
    private Long activePositions;

    @Schema(description = "累计录用人数")
    private Long totalHires;
}

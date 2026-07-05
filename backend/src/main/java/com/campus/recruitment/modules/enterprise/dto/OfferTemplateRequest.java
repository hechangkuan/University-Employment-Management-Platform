package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Offer模板请求")
public class OfferTemplateRequest {
    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "模板内容")
    private String content;

    @Schema(description = "薪资")
    private String salary;

    @Schema(description = "入职地点")
    private String entryLocation;

    @Schema(description = "合同年限")
    private Integer contractYears;

    @Schema(description = "试用期月数")
    private Integer probationMonths;
}

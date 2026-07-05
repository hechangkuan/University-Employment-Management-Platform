package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "发送Offer请求")
public class OfferSendRequest {
    @Schema(description = "申请ID")
    private Long applicationId;

    @Schema(description = "薪资")
    private String salary;

    @Schema(description = "入职日期")
    private LocalDate entryDate;

    @Schema(description = "入职地点")
    private String entryLocation;

    @Schema(description = "合同年限")
    private Integer contractYears;

    @Schema(description = "试用期月数")
    private Integer probationMonths;

    @Schema(description = "Offer描述")
    private String description;

    @Schema(description = "Offer模板ID")
    private Long templateId;
}

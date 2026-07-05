package com.campus.recruitment.modules.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "学生端申请记录视图")
public class StudentApplicationVO {
    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "职位标题")
    private String positionTitle;

    @Schema(description = "企业名称")
    private String enterpriseName;

    @Schema(description = "企业Logo")
    private String enterpriseLogo;

    @Schema(description = "申请状态")
    private Integer status;

    @Schema(description = "状态标签")
    private String statusLabel;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

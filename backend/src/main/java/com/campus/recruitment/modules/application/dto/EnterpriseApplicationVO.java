package com.campus.recruitment.modules.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "企业端申请记录视图")
public class EnterpriseApplicationVO {
    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "学院名称")
    private String collegeName;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "学历")
    private String degree;

    @Schema(description = "简历ID")
    private Long resumeId;

    @Schema(description = "职位标题")
    private String positionTitle;

    @Schema(description = "申请状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "匹配分数")
    private Integer matchScore;
}

package com.campus.recruitment.modules.position.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "职位列表视图")
public class PositionListVO {
    @Schema(description = "职位ID")
    private Long id;

    @Schema(description = "职位标题")
    private String title;

    @Schema(description = "企业ID")
    private Long enterpriseId;

    @Schema(description = "企业名称")
    private String enterpriseName;

    @Schema(description = "企业Logo")
    private String enterpriseLogo;

    @Schema(description = "职位类别")
    private String category;

    @Schema(description = "职位类型 0-全职 1-实习 2-兼职")
    private Integer type;

    @Schema(description = "最低薪资")
    private BigDecimal salaryMin;

    @Schema(description = "最高薪资")
    private BigDecimal salaryMax;

    @Schema(description = "工作城市")
    private String city;

    @Schema(description = "学历要求")
    private String degreeRequired;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "申请量")
    private Integer applyCount;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "截止时间")
    private LocalDateTime deadline;

    @Schema(description = "是否已收藏")
    private Boolean isBookmarked;
}

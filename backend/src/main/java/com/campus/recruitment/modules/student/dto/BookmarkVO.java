package com.campus.recruitment.modules.student.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "收藏视图")
public class BookmarkVO {
    @Schema(description = "收藏ID")
    private Long id;

    @Schema(description = "职位ID")
    private Long positionId;

    @Schema(description = "职位标题")
    private String positionTitle;

    @Schema(description = "企业名称")
    private String enterpriseName;

    @Schema(description = "最低薪资")
    private BigDecimal salaryMin;

    @Schema(description = "最高薪资")
    private BigDecimal salaryMax;

    @Schema(description = "工作城市")
    private String city;

    @Schema(description = "收藏时间")
    private LocalDateTime createTime;
}

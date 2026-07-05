package com.campus.recruitment.modules.position.dto;

import com.campus.recruitment.modules.enterprise.dto.EnterprisePublicVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "职位详情视图")
public class PositionDetailVO extends PositionListVO {
    @Schema(description = "招聘人数")
    private Integer headcount;

    @Schema(description = "专业要求")
    private String majorRequired;

    @Schema(description = "薪资详情")
    private String salaryDetail;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "职位描述")
    private String description;

    @Schema(description = "任职要求")
    private String requirement;

    @Schema(description = "福利待遇")
    private String benefit;

    @Schema(description = "状态 0-关闭 1-招聘中 2-已招满")
    private Integer status;

    @Schema(description = "技能标签")
    private List<String> skills;

    @Schema(description = "企业信息")
    private EnterprisePublicVO enterprise;
}

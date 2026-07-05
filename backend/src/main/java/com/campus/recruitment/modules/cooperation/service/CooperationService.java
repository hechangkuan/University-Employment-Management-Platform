package com.campus.recruitment.modules.cooperation.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.cooperation.dto.CooperationVO;
import com.campus.recruitment.modules.cooperation.dto.CreateCooperationRequest;
import com.campus.recruitment.modules.cooperation.entity.Cooperation;

public interface CooperationService {

    PageResult<CooperationVO> listEnterpriseCooperations(Page<Cooperation> page);

    Cooperation applyCooperation(CreateCooperationRequest req);

    void auditCooperation(Long coopId, Integer auditStatus, String remark);

    PageResult<CooperationVO> listAdminCooperations(Integer status, Page<Cooperation> page);
}

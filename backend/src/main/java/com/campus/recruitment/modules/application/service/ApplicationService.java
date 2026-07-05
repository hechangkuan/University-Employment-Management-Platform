package com.campus.recruitment.modules.application.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.modules.application.entity.Application;

public interface ApplicationService {

    void apply(Long studentId, Long positionId, Long resumeId, String message);

    Page<Application> listStudentApplications(Long studentId, Integer status, Page<Application> page);

    Page<Application> listEnterpriseApplications(Long enterpriseId, Long positionId, Integer status, Page<Application> page);

    void updateApplicationStatus(Long applicationId, Integer status, String remark);

    void withdrawApplication(Long applicationId, Long studentId);
}

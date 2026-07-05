package com.campus.recruitment.modules.enterprise.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.enterprise.dto.*;
import com.campus.recruitment.modules.enterprise.entity.RecruitPlan;
import com.campus.recruitment.modules.interview.dto.BatchInterviewRequest;

import java.util.Map;

public interface EnterpriseService {

    // ========== Existing methods ==========

    EnterpriseProfileVO getEnterpriseProfile();

    void updateEnterpriseProfile(UpdateEnterpriseRequest req);

    EnterprisePublicVO getPublicEnterprise(Long enterpriseId);

    EnterpriseDashboardVO getEnterpriseDashboard();

    RecruitPlan createRecruitPlan(CreatePlanRequest req);

    RecruitPlan updateRecruitPlan(Long planId, UpdatePlanRequest req);

    void deleteRecruitPlan(Long planId);

    PageResult<RecruitPlan> listRecruitPlans(Page<RecruitPlan> page);

    // ========== 企业信息 ==========

    Object getProfile();

    Object updateProfile(EnterpriseUpdateRequest request);

    Object getDashboard();

    // ========== 职位管理 ==========

    PageResult<?> getPositions(int page, int size, Integer status);

    Object createPosition(PositionCreateRequest request);

    Object updatePosition(Long positionId, PositionUpdateRequest request);

    void offlinePosition(Long positionId);

    void republishPosition(Long positionId);

    // ========== 投递管理 ==========

    PageResult<?> getApplications(int page, int size, Long positionId, Integer status);

    void updateApplicationStatus(Long applicationId, Map<String, Object> params);

    // ========== 面试管理 ==========

    Object scheduleInterview(InterviewScheduleRequest request);

    void batchScheduleInterviews(BatchInterviewRequest request);

    PageResult<?> getInterviews(int page, int size, Integer status);

    Object getInterviewCalendar();

    void submitInterviewFeedback(Long id, Map<String, Object> feedback);

    // ========== Offer管理 ==========

    PageResult<?> getOffers(int page, int size, Integer status);

    Object sendOffer(OfferSendRequest request);

    // ========== 招聘计划 ==========

    PageResult<?> getRecruitPlans(int page, int size);

    Object createRecruitPlan(RecruitPlanRequest request);

    Object updateRecruitPlan(Long planId, RecruitPlanRequest request);

    // ========== Offer模板 ==========

    PageResult<?> getOfferTemplates(int page, int size);

    Object createOfferTemplate(OfferTemplateRequest request);

    Object updateOfferTemplate(Long templateId, OfferTemplateRequest request);

    void deleteOfferTemplate(Long templateId);

    // ========== 招聘会 ==========

    void registerJobFair(Long fairId);

    // ========== 校企合作 ==========

    PageResult<?> getCooperations(int page, int size);

    Object applyCooperation(CooperationApplyRequest request);
}

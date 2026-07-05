package com.campus.recruitment.modules.enterprise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.application.entity.Application;
import com.campus.recruitment.modules.application.mapper.ApplicationMapper;
import com.campus.recruitment.modules.enterprise.dto.*;
import com.campus.recruitment.modules.enterprise.entity.Enterprise;
import com.campus.recruitment.modules.enterprise.entity.RecruitPlan;
import com.campus.recruitment.modules.enterprise.mapper.EnterpriseMapper;
import com.campus.recruitment.modules.enterprise.mapper.RecruitPlanMapper;
import com.campus.recruitment.modules.enterprise.service.EnterpriseService;
import com.campus.recruitment.modules.interview.dto.BatchInterviewRequest;
import com.campus.recruitment.modules.interview.entity.Interview;
import com.campus.recruitment.modules.interview.mapper.InterviewMapper;
import com.campus.recruitment.modules.position.entity.Position;
import com.campus.recruitment.modules.position.mapper.PositionMapper;
import com.campus.recruitment.security.auth.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EnterpriseServiceImpl implements EnterpriseService {

    private final EnterpriseMapper enterpriseMapper;
    private final RecruitPlanMapper recruitPlanMapper;
    private final PositionMapper positionMapper;
    private final ApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;

    @Override
    public EnterpriseProfileVO getEnterpriseProfile() {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }
        return EnterpriseProfileVO.builder()
                .enterpriseId(enterprise.getId())
                .companyName(enterprise.getCompanyName())
                .creditCode(enterprise.getCreditCode())
                .companyType(enterprise.getCompanyType())
                .industry(enterprise.getIndustry())
                .companySize(enterprise.getCompanySize())
                .city(enterprise.getCity())
                .website(enterprise.getWebsite())
                .description(enterprise.getDescription())
                .logo(enterprise.getLogo())
                .contactName(enterprise.getContactName())
                .contactPhone(enterprise.getContactPhone())
                .auditStatus(enterprise.getAuditStatus())
                .build();
    }

    @Override
    public void updateEnterpriseProfile(UpdateEnterpriseRequest req) {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        UpdateWrapper<Enterprise> uw = new UpdateWrapper<>();
        uw.lambda().eq(Enterprise::getId, enterprise.getId());

        boolean criticalChanged = false;

        if (req.getCompanyName() != null) {
            uw.lambda().set(Enterprise::getCompanyName, req.getCompanyName());
            if (req.getCompanyName().equals(enterprise.getCompanyName())) {
                criticalChanged = true;
            }
        }
        if (req.getCompanyType() != null) {
            uw.lambda().set(Enterprise::getCompanyType, req.getCompanyType());
        }
        if (req.getIndustry() != null) {
            uw.lambda().set(Enterprise::getIndustry, req.getIndustry());
        }
        if (req.getCompanySize() != null) {
            uw.lambda().set(Enterprise::getCompanySize, req.getCompanySize());
        }
        if (req.getProvince() != null) {
            uw.lambda().set(Enterprise::getProvince, req.getProvince());
        }
        if (req.getCity() != null) {
            uw.lambda().set(Enterprise::getCity, req.getCity());
        }
        if (req.getAddress() != null) {
            uw.lambda().set(Enterprise::getAddress, req.getAddress());
        }
        if (req.getWebsite() != null) {
            uw.lambda().set(Enterprise::getWebsite, req.getWebsite());
        }
        if (req.getDescription() != null) {
            uw.lambda().set(Enterprise::getDescription, req.getDescription());
        }
        if (req.getContactName() != null) {
            uw.lambda().set(Enterprise::getContactName, req.getContactName());
        }
        if (req.getContactPhone() != null) {
            uw.lambda().set(Enterprise::getContactPhone, req.getContactPhone());
        }

        // Reset audit status if critical fields changed
        if (criticalChanged) {
            uw.lambda().set(Enterprise::getAuditStatus, 0);
        }

        enterpriseMapper.update(null, uw);
    }

    @Override
    public EnterprisePublicVO getPublicEnterprise(Long enterpriseId) {
        Enterprise enterprise = enterpriseMapper.selectById(enterpriseId);
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        Long activePositions = positionMapper.selectCount(
                new LambdaQueryWrapper<Position>()
                        .eq(Position::getEnterpriseId, enterpriseId)
                        .eq(Position::getStatus, 1));

        Long totalHires = applicationMapper.selectCount(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getStatus, 5)
                        .inSql(Application::getPositionId,
                                "SELECT id FROM pos_position WHERE enterprise_id = " + enterpriseId));

        return EnterprisePublicVO.builder()
                .enterpriseId(enterprise.getId())
                .companyName(enterprise.getCompanyName())
                .companyType(enterprise.getCompanyType())
                .industry(enterprise.getIndustry())
                .companySize(enterprise.getCompanySize())
                .city(enterprise.getCity())
                .website(enterprise.getWebsite())
                .description(enterprise.getDescription())
                .logo(enterprise.getLogo())
                .activePositions(activePositions)
                .totalHires(totalHires)
                .build();
    }

    @Override
    public EnterpriseDashboardVO getEnterpriseDashboard() {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        Long enterpriseId = enterprise.getId();

        Long totalPositions = positionMapper.selectCount(
                new LambdaQueryWrapper<Position>().eq(Position::getEnterpriseId, enterpriseId));
        Long activePositions = positionMapper.selectCount(
                new LambdaQueryWrapper<Position>()
                        .eq(Position::getEnterpriseId, enterpriseId)
                        .eq(Position::getStatus, 1));
        Long totalApplications = applicationMapper.selectCount(
                new LambdaQueryWrapper<Application>()
                        .inSql(Application::getPositionId,
                                "SELECT id FROM pos_position WHERE enterprise_id = " + enterpriseId));
        Long interviewCount = interviewMapper.selectCount(
                new LambdaQueryWrapper<Interview>().eq(Interview::getEnterpriseId, enterpriseId));
        Long offerCount = applicationMapper.selectCount(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getStatus, 4)
                        .inSql(Application::getPositionId,
                                "SELECT id FROM pos_position WHERE enterprise_id = " + enterpriseId));
        Long hireCount = applicationMapper.selectCount(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getStatus, 5)
                        .inSql(Application::getPositionId,
                                "SELECT id FROM pos_position WHERE enterprise_id = " + enterpriseId));

        Map<String, Object> funnelData = new HashMap<>();
        funnelData.put("allApplications", totalApplications);
        funnelData.put("interviewed", interviewCount);
        funnelData.put("offered", offerCount);
        funnelData.put("hired", hireCount);

        return EnterpriseDashboardVO.builder()
                .totalPositions(totalPositions)
                .activePositions(activePositions)
                .totalApplications(totalApplications)
                .interviewCount(interviewCount)
                .offerCount(offerCount)
                .hireCount(hireCount)
                .funnelData(funnelData)
                .build();
    }

    @Override
    public RecruitPlan createRecruitPlan(CreatePlanRequest req) {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        RecruitPlan plan = new RecruitPlan();
        plan.setEnterpriseId(enterprise.getId());
        plan.setPlanName(req.getPlanName());
        plan.setAcademicYear(req.getAcademicYear());
        plan.setSemester(req.getSemester());
        plan.setTargetColleges(req.getTargetColleges());
        plan.setTargetMajors(req.getTargetMajors());
        plan.setPlanHeadcount(req.getPlanHeadcount());
        plan.setStartDate(req.getStartDate());
        plan.setEndDate(req.getEndDate());
        plan.setStatus(0);

        recruitPlanMapper.insert(plan);
        return plan;
    }

    @Override
    public RecruitPlan updateRecruitPlan(Long planId, UpdatePlanRequest req) {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        RecruitPlan plan = recruitPlanMapper.selectById(planId);
        if (plan == null || !plan.getEnterpriseId().equals(enterprise.getId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "recruit plan not found");
        }

        UpdateWrapper<RecruitPlan> uw = new UpdateWrapper<>();
        uw.lambda().eq(RecruitPlan::getId, planId);

        if (req.getPlanName() != null) {
            uw.lambda().set(RecruitPlan::getPlanName, req.getPlanName());
        }
        if (req.getAcademicYear() != null) {
            uw.lambda().set(RecruitPlan::getAcademicYear, req.getAcademicYear());
        }
        if (req.getSemester() != null) {
            uw.lambda().set(RecruitPlan::getSemester, req.getSemester());
        }
        if (req.getTargetColleges() != null) {
            uw.lambda().set(RecruitPlan::getTargetColleges, req.getTargetColleges());
        }
        if (req.getTargetMajors() != null) {
            uw.lambda().set(RecruitPlan::getTargetMajors, req.getTargetMajors());
        }
        if (req.getPlanHeadcount() != null) {
            uw.lambda().set(RecruitPlan::getPlanHeadcount, req.getPlanHeadcount());
        }
        if (req.getStartDate() != null) {
            uw.lambda().set(RecruitPlan::getStartDate, req.getStartDate());
        }
        if (req.getEndDate() != null) {
            uw.lambda().set(RecruitPlan::getEndDate, req.getEndDate());
        }

        recruitPlanMapper.update(null, uw);
        return recruitPlanMapper.selectById(planId);
    }

    @Override
    public void deleteRecruitPlan(Long planId) {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        RecruitPlan plan = recruitPlanMapper.selectById(planId);
        if (plan == null || !plan.getEnterpriseId().equals(enterprise.getId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "recruit plan not found");
        }

        recruitPlanMapper.deleteById(planId);
    }

    @Override
    public PageResult<RecruitPlan> listRecruitPlans(Page<RecruitPlan> page) {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
                new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        LambdaQueryWrapper<RecruitPlan> qw = new LambdaQueryWrapper<RecruitPlan>()
                .eq(RecruitPlan::getEnterpriseId, enterprise.getId())
                .orderByDesc(RecruitPlan::getCreateTime);

        Page<RecruitPlan> result = recruitPlanMapper.selectPage(page, qw);
        return PageResult.of(result);
    }

    // ========== 企业信息 ==========

    @Override
    public Object getProfile() {
        return getEnterpriseProfile();
    }

    @Override
    public Object updateProfile(EnterpriseUpdateRequest request) {
        UpdateEnterpriseRequest req = new UpdateEnterpriseRequest();
        req.setCompanyName(request.getCompanyName());
        req.setCompanyType(request.getCompanyType());
        req.setIndustry(request.getIndustry());
        req.setCompanySize(request.getCompanySize());
        req.setProvince(request.getProvince());
        req.setCity(request.getCity());
        req.setAddress(request.getAddress());
        req.setWebsite(request.getWebsite());
        req.setDescription(request.getDescription());
        req.setContactName(request.getContactName());
        req.setContactPhone(request.getContactPhone());
        updateEnterpriseProfile(req);
        return null;
    }

    @Override
    public Object getDashboard() {
        return getEnterpriseDashboard();
    }

    // ========== 职位管理 ==========

    @Override
    public PageResult<?> getPositions(int page, int size, Integer status) {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
            new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) return PageResult.of(new ArrayList<>(), 0L, page, size);
        Page<Position> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getEnterpriseId, enterprise.getId());
        if (status != null) wrapper.eq(Position::getStatus, status);
        wrapper.orderByDesc(Position::getCreateTime);
        Page<Position> result = positionMapper.selectPage(pageObj, wrapper);
        return PageResult.of(result);
    }

    @Override
    public Object createPosition(PositionCreateRequest request) {
        Long userId = UserContextHolder.getUserId();
        Enterprise enterprise = enterpriseMapper.selectOne(
            new LambdaQueryWrapper<Enterprise>().eq(Enterprise::getUserId, userId));
        if (enterprise == null) throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        Position pos = new Position();
        pos.setEnterpriseId(enterprise.getId());
        pos.setTitle(request.getTitle());
        pos.setCategory(request.getCategory());
        pos.setType(request.getType());
        pos.setCity(request.getCity());
        pos.setDistrict(request.getDistrict());
        if (request.getSalaryMin() != null) pos.setSalaryMin(request.getSalaryMin().intValue());
        if (request.getSalaryMax() != null) pos.setSalaryMax(request.getSalaryMax().intValue());
        pos.setDegreeRequired(request.getDegreeRequired());
        if (request.getMajorRequired() != null && !request.getMajorRequired().isEmpty()) {
            pos.setMajorRequired(String.join(",", request.getMajorRequired()));
        }
        pos.setHeadcount(request.getHeadcount());
        if (request.getDeadline() != null) pos.setDeadline(request.getDeadline().toLocalDate());
        pos.setDescription(request.getDescription());
        pos.setRequirement(request.getRequirement());
        pos.setBenefit(request.getBenefit());
        pos.setStatus(0);
        pos.setViewCount(0);
        pos.setApplyCount(0);
        pos.setPublishTime(LocalDateTime.now());
        positionMapper.insert(pos);
        return pos.getId();
    }

    @Override
    public Object updatePosition(Long positionId, PositionUpdateRequest request) {
        Position pos = positionMapper.selectById(positionId);
        if (pos == null) throw new BusinessException(ResultCode.POSITION_NOT_FOUND);
        if (request.getTitle() != null) pos.setTitle(request.getTitle());
        if (request.getCategory() != null) pos.setCategory(request.getCategory());
        if (request.getType() != null) pos.setType(request.getType());
        if (request.getCity() != null) pos.setCity(request.getCity());
        if (request.getSalaryMin() != null) pos.setSalaryMin(request.getSalaryMin());
        if (request.getSalaryMax() != null) pos.setSalaryMax(request.getSalaryMax());
        if (request.getDescription() != null) pos.setDescription(request.getDescription());
        if (request.getRequirement() != null) pos.setRequirement(request.getRequirement());
        if (request.getBenefit() != null) pos.setBenefit(request.getBenefit());
        if (request.getHeadcount() != null) pos.setHeadcount(request.getHeadcount());
        if (request.getDeadline() != null) pos.setDeadline(request.getDeadline());
        positionMapper.updateById(pos);
        return pos;
    }

    @Override
    public void offlinePosition(Long positionId) {
        Position pos = positionMapper.selectById(positionId);
        if (pos != null) { pos.setStatus(2); positionMapper.updateById(pos); }
    }

    @Override
    public void republishPosition(Long positionId) {
        Position pos = positionMapper.selectById(positionId);
        if (pos != null) { pos.setStatus(0); pos.setPublishTime(LocalDateTime.now()); positionMapper.updateById(pos); }
    }

    // ========== 投递管理 ==========

    @Override
    public PageResult<?> getApplications(int page, int size, Long positionId, Integer status) {
        return PageResult.of(new ArrayList<>(), 0L, page, size);
    }

    @Override
    public void updateApplicationStatus(Long applicationId, Map<String, Object> params) {
        log.warn("Stub: updateApplicationStatus {}", applicationId);
    }

    // ========== 面试管理 ==========

    @Override
    public Object scheduleInterview(InterviewScheduleRequest request) {
        log.warn("Stub: scheduleInterview");
        return null;
    }

    @Override
    public void batchScheduleInterviews(BatchInterviewRequest request) {
        log.warn("Stub: batchScheduleInterviews");
    }

    @Override
    public PageResult<?> getInterviews(int page, int size, Integer status) {
        return PageResult.of(new ArrayList<>(), 0L, page, size);
    }

    @Override
    public Object getInterviewCalendar() {
        return new ArrayList<>();
    }

    @Override
    public void submitInterviewFeedback(Long id, Map<String, Object> feedback) {
        log.warn("Stub: submitInterviewFeedback {}", id);
    }

    // ========== Offer管理 ==========

    @Override
    public PageResult<?> getOffers(int page, int size, Integer status) {
        return PageResult.of(new ArrayList<>(), 0L, page, size);
    }

    @Override
    public Object sendOffer(OfferSendRequest request) {
        log.warn("Stub: sendOffer");
        return null;
    }

    // ========== 招聘计划 ==========

    @Override
    public PageResult<?> getRecruitPlans(int page, int size) {
        Page<RecruitPlan> pageObj = new Page<>(page, size);
        return listRecruitPlans(pageObj);
    }

    @Override
    public Object createRecruitPlan(RecruitPlanRequest request) {
        CreatePlanRequest req = new CreatePlanRequest();
        req.setPlanName(request.getPlanName());
        req.setAcademicYear(request.getAcademicYear());
        req.setSemester(request.getSemester());
        req.setTargetColleges(request.getTargetColleges());
        req.setTargetMajors(request.getTargetMajors());
        req.setPlanHeadcount(request.getPlanHeadcount());
        req.setStartDate(request.getStartDate());
        req.setEndDate(request.getEndDate());
        return createRecruitPlan(req);
    }

    @Override
    public Object updateRecruitPlan(Long planId, RecruitPlanRequest request) {
        UpdatePlanRequest req = new UpdatePlanRequest();
        req.setPlanName(request.getPlanName());
        req.setAcademicYear(request.getAcademicYear());
        req.setSemester(request.getSemester());
        req.setTargetColleges(request.getTargetColleges());
        req.setTargetMajors(request.getTargetMajors());
        req.setPlanHeadcount(request.getPlanHeadcount());
        req.setStartDate(request.getStartDate());
        req.setEndDate(request.getEndDate());
        return updateRecruitPlan(planId, req);
    }

    // ========== Offer模板 ==========

    @Override
    public PageResult<?> getOfferTemplates(int page, int size) {
        return PageResult.of(new ArrayList<>(), 0L, page, size);
    }

    @Override
    public Object createOfferTemplate(OfferTemplateRequest request) {
        log.warn("Stub: createOfferTemplate");
        return null;
    }

    @Override
    public Object updateOfferTemplate(Long templateId, OfferTemplateRequest request) {
        log.warn("Stub: updateOfferTemplate");
        return null;
    }

    @Override
    public void deleteOfferTemplate(Long templateId) {
        log.warn("Stub: deleteOfferTemplate");
    }

    // ========== 招聘会 ==========

    @Override
    public void registerJobFair(Long fairId) {
        log.warn("Stub: registerJobFair {}", fairId);
    }

    // ========== 校企合作 ==========

    @Override
    public PageResult<?> getCooperations(int page, int size) {
        return PageResult.of(new ArrayList<>(), 0L, page, size);
    }

    @Override
    public Object applyCooperation(CooperationApplyRequest request) {
        log.warn("Stub: applyCooperation");
        return null;
    }
}

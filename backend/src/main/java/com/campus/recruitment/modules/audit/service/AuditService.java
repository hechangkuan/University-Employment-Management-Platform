package com.campus.recruitment.modules.audit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.audit.dto.AnnouncementRequest;
import com.campus.recruitment.modules.audit.dto.AuditRequest;
import com.campus.recruitment.modules.audit.dto.JobFairCreateRequest;
import com.campus.recruitment.modules.audit.dto.SystemNotificationRequest;
import com.campus.recruitment.modules.enterprise.entity.Enterprise;
import com.campus.recruitment.modules.position.entity.Position;

import java.util.Map;

public interface AuditService {

    Page<Enterprise> listPendingEnterprises(Page<Enterprise> page);

    void auditEnterprise(Long enterpriseId, Integer auditStatus, String remark);

    Page<Position> listPendingPositions(Page<Position> page);

    void auditPosition(Long positionId, Integer auditStatus, String remark);

    // ========== 审核管理 (AdminController-compatible methods) ==========

    PageResult<?> getPendingEnterprises(int page, int size);

    void auditEnterprise(Long enterpriseId, AuditRequest request);

    PageResult<?> getPendingPositions(int page, int size);

    void auditPosition(Long positionId, AuditRequest request);

    PageResult<?> getAuditRecords(int page, int size, String targetType, Long targetId);

    // ========== 数据分析 ==========

    Object getAnalyticsDashboard();

    Object getEmploymentRate(Long collegeId, Long majorId, String grade);

    Object getDestinationDistribution(String year, String groupBy);

    Object getSalaryDistribution(Long collegeId, Long majorId);

    Object getTrend(Integer startYear, Integer endYear);

    Object exportReport(String type, String format);

    Object generateAnnualReport(Integer year);

    // ========== 招聘会管理 ==========

    Object createJobFair(JobFairCreateRequest request);

    void updateJobFairStatus(Long fairId, Map<String, Integer> params);

    void auditParticipant(Long fairId, Long participantId, Map<String, Object> params);

    // ========== 公告管理 ==========

    Object createAnnouncement(AnnouncementRequest request);

    Object updateAnnouncement(Long id, AnnouncementRequest request);

    void toggleAnnouncementTop(Long id);

    void offlineAnnouncement(Long id);

    // ========== 校企合作审核 ==========

    PageResult<?> getCooperations(int page, int size, Integer status);

    void auditCooperation(Long coopId, AuditRequest request);

    // ========== 系统通知 ==========

    void sendSystemNotification(SystemNotificationRequest request);
}

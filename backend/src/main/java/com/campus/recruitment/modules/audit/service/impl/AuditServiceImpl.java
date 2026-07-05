package com.campus.recruitment.modules.audit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.audit.dto.*;
import com.campus.recruitment.modules.audit.entity.AuditLog;
import com.campus.recruitment.modules.audit.mapper.AuditLogMapper;
import com.campus.recruitment.modules.audit.service.AuditService;
import com.campus.recruitment.modules.enterprise.entity.Enterprise;
import com.campus.recruitment.modules.enterprise.mapper.EnterpriseMapper;
import com.campus.recruitment.modules.position.entity.Position;
import com.campus.recruitment.modules.position.mapper.PositionMapper;
import com.campus.recruitment.security.auth.UserContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@RequiredArgsConstructor
@Service
public class AuditServiceImpl implements AuditService {

    private final EnterpriseMapper enterpriseMapper;
    private final PositionMapper positionMapper;
    private final AuditLogMapper auditLogMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<Enterprise> listPendingEnterprises(Page<Enterprise> page) {
        LambdaQueryWrapper<Enterprise> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enterprise::getAuditStatus, 0)
                .orderByDesc(Enterprise::getCreateTime);
        return enterpriseMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditEnterprise(Long enterpriseId, Integer auditStatus, String remark) {
        Enterprise enterprise = enterpriseMapper.selectById(enterpriseId);
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        enterprise.setAuditStatus(auditStatus);
        enterpriseMapper.updateById(enterprise);

        // Create audit log
        AuditLog auditLog = new AuditLog();
        auditLog.setTargetType("enterprise");
        auditLog.setTargetId(enterpriseId);
        auditLog.setAction(auditStatus == 1 ? "approve" : "reject");
        auditLog.setOperatorId(UserContextHolder.getUserId());
        auditLog.setAuditStatus(auditStatus);
        auditLog.setRemark(remark);
        auditLogMapper.insert(auditLog);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Position> listPendingPositions(Page<Position> page) {
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getStatus, 0)
                .orderByDesc(Position::getCreateTime);
        return positionMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPosition(Long positionId, Integer auditStatus, String remark) {
        Position position = positionMapper.selectById(positionId);
        if (position == null) {
            throw new BusinessException(ResultCode.POSITION_NOT_FOUND);
        }

        if (auditStatus == 1) {
            position.setStatus(1);
        } else {
            position.setStatus(3);
        }
        positionMapper.updateById(position);

        // Create audit log
        AuditLog auditLog = new AuditLog();
        auditLog.setTargetType("position");
        auditLog.setTargetId(positionId);
        auditLog.setAction(auditStatus == 1 ? "approve" : "reject");
        auditLog.setOperatorId(UserContextHolder.getUserId());
        auditLog.setAuditStatus(auditStatus);
        auditLog.setRemark(remark);
        auditLogMapper.insert(auditLog);
    }

    // ========== 审核管理 - AdminController compatible wrappers ==========

    @Override
    @Transactional(readOnly = true)
    public PageResult<?> getPendingEnterprises(int page, int size) {
        Page<Enterprise> pageObj = new Page<>(page, size);
        return PageResult.of(listPendingEnterprises(pageObj));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditEnterprise(Long enterpriseId, AuditRequest request) {
        auditEnterprise(enterpriseId, request.getStatus(), request.getReason());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<?> getPendingPositions(int page, int size) {
        Page<Position> pageObj = new Page<>(page, size);
        return PageResult.of(listPendingPositions(pageObj));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPosition(Long positionId, AuditRequest request) {
        auditPosition(positionId, request.getStatus(), request.getReason());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<?> getAuditRecords(int page, int size, String targetType, Long targetId) {
        Page<AuditLog> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();
        if (targetType != null && !targetType.isEmpty()) {
            wrapper.eq(AuditLog::getTargetType, targetType);
        }
        if (targetId != null) {
            wrapper.eq(AuditLog::getTargetId, targetId);
        }
        wrapper.orderByDesc(AuditLog::getCreateTime);
        return PageResult.of(auditLogMapper.selectPage(pageObj, wrapper));
    }

    // ========== 数据分析 (placeholder) ==========

    @Override
    @Transactional(readOnly = true)
    public Object getAnalyticsDashboard() {
        // TODO: implement analytics dashboard
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Object getEmploymentRate(Long collegeId, Long majorId, String grade) {
        // TODO: implement employment rate
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Object getDestinationDistribution(String year, String groupBy) {
        // TODO: implement destination distribution
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Object getSalaryDistribution(Long collegeId, Long majorId) {
        // TODO: implement salary distribution
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Object getTrend(Integer startYear, Integer endYear) {
        // TODO: implement trend
        return null;
    }

    @Override
    public Object exportReport(String type, String format) {
        // TODO: implement report export
        return null;
    }

    @Override
    public Object generateAnnualReport(Integer year) {
        // TODO: implement annual report generation
        return null;
    }

    // ========== 招聘会管理 (placeholder) ==========

    @Override
    public Object createJobFair(JobFairCreateRequest request) {
        // TODO: implement job fair creation
        return null;
    }

    @Override
    public void updateJobFairStatus(Long fairId, Map<String, Integer> params) {
        // TODO: implement job fair status update
    }

    @Override
    public void auditParticipant(Long fairId, Long participantId, Map<String, Object> params) {
        // TODO: implement participant audit
    }

    // ========== 公告管理 (placeholder) ==========

    @Override
    public Object createAnnouncement(AnnouncementRequest request) {
        // TODO: implement announcement creation
        return null;
    }

    @Override
    public Object updateAnnouncement(Long id, AnnouncementRequest request) {
        // TODO: implement announcement update
        return null;
    }

    @Override
    public void toggleAnnouncementTop(Long id) {
        // TODO: implement toggle announcement top
    }

    @Override
    public void offlineAnnouncement(Long id) {
        // TODO: implement offline announcement
    }

    // ========== 校企合作审核 (placeholder) ==========

    @Override
    @Transactional(readOnly = true)
    public PageResult<?> getCooperations(int page, int size, Integer status) {
        // TODO: implement cooperations list
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditCooperation(Long coopId, AuditRequest request) {
        // TODO: implement cooperation audit
    }

    // ========== 系统通知 (placeholder) ==========

    @Override
    public void sendSystemNotification(SystemNotificationRequest request) {
        // TODO: implement system notification sending
    }
}

package com.campus.recruitment.modules.application.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.application.entity.Application;
import com.campus.recruitment.modules.application.mapper.ApplicationMapper;
import com.campus.recruitment.modules.application.service.ApplicationService;
import com.campus.recruitment.modules.position.entity.Position;
import com.campus.recruitment.modules.position.mapper.PositionMapper;
import com.campus.recruitment.modules.resume.entity.Resume;
import com.campus.recruitment.modules.resume.mapper.ResumeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationMapper applicationMapper;
    private final PositionMapper positionMapper;
    private final ResumeMapper resumeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(Long studentId, Long positionId, Long resumeId, String message) {
        // Check not already applied
        Long count = applicationMapper.selectCount(
                new LambdaQueryWrapper<Application>()
                        .eq(Application::getStudentId, studentId)
                        .eq(Application::getPositionId, positionId)
                        .ne(Application::getStatus, 7));
        if (count > 0) {
            throw new BusinessException(ResultCode.ALREADY_APPLIED);
        }

        // Check position exists and is active
        Position position = positionMapper.selectById(positionId);
        if (position == null) {
            throw new BusinessException(ResultCode.POSITION_NOT_FOUND);
        }
        if (position.getStatus() != 1) {
            throw new BusinessException(ResultCode.POSITION_CLOSED);
        }

        // Check resume exists
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException(ResultCode.RESUME_INCOMPLETE);
        }

        Application application = new Application();
        application.setStudentId(studentId);
        application.setPositionId(positionId);
        application.setResumeId(resumeId);
        application.setCoverMessage(message);
        application.setStatus(0);
        application.setMatchScore(0);
        applicationMapper.insert(application);

        // Increment apply count on position
        position.setApplyCount(position.getApplyCount() + 1);
        positionMapper.updateById(position);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Application> listStudentApplications(Long studentId, Integer status, Page<Application> page) {
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Application::getStudentId, studentId);
        if (status != null) {
            wrapper.eq(Application::getStatus, status);
        }
        wrapper.orderByDesc(Application::getCreateTime);
        return applicationMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Application> listEnterpriseApplications(Long enterpriseId, Long positionId,
                                                         Integer status, Page<Application> page) {
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<>();
        if (positionId != null) {
            wrapper.eq(Application::getPositionId, positionId);
        }
        if (status != null) {
            wrapper.eq(Application::getStatus, status);
        }
        wrapper.orderByDesc(Application::getCreateTime);
        return applicationMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApplicationStatus(Long applicationId, Integer status, String remark) {
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND);
        }
        application.setStatus(status);
        application.setRemark(remark);
        applicationMapper.updateById(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawApplication(Long applicationId, Long studentId) {
        Application application = applicationMapper.selectById(applicationId);
        if (application == null || !application.getStudentId().equals(studentId)) {
            throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND);
        }
        if (application.getStatus() != 0) {
            throw new BusinessException(ResultCode.CANNOT_WITHDRAW);
        }
        application.setStatus(7);
        applicationMapper.updateById(application);
    }
}

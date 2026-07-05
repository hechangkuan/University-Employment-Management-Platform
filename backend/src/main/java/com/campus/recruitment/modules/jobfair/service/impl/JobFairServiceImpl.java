package com.campus.recruitment.modules.jobfair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.jobfair.entity.JobFair;
import com.campus.recruitment.modules.jobfair.entity.JobFairParticipant;
import com.campus.recruitment.modules.jobfair.entity.JobFairRegistration;
import com.campus.recruitment.modules.jobfair.mapper.JobFairMapper;
import com.campus.recruitment.modules.jobfair.mapper.JobFairParticipantMapper;
import com.campus.recruitment.modules.jobfair.mapper.JobFairRegistrationMapper;
import com.campus.recruitment.modules.jobfair.service.JobFairService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class JobFairServiceImpl implements JobFairService {

    private final JobFairMapper jobFairMapper;
    private final JobFairParticipantMapper jobFairParticipantMapper;
    private final JobFairRegistrationMapper jobFairRegistrationMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<JobFair> listJobFairs(Integer type, Integer status, Page<JobFair> page) {
        LambdaQueryWrapper<JobFair> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(JobFair::getType, type);
        }
        if (status != null) {
            wrapper.eq(JobFair::getStatus, status);
        } else {
            wrapper.ge(JobFair::getStatus, 1);
        }
        wrapper.orderByDesc(JobFair::getStartTime);
        return jobFairMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public JobFair getJobFairDetail(Long fairId) {
        JobFair jobFair = jobFairMapper.selectById(fairId);
        if (jobFair == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "job fair not found");
        }
        return jobFair;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createJobFair(JobFair fair) {
        fair.setCurrentEnterprises(0);
        fair.setCurrentStudents(0);
        fair.setStatus(0);
        jobFairMapper.insert(fair);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJobFairStatus(Long fairId, Integer status) {
        JobFair jobFair = jobFairMapper.selectById(fairId);
        if (jobFair == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "job fair not found");
        }
        jobFair.setStatus(status);
        jobFairMapper.updateById(jobFair);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerEnterprise(Long fairId, Long enterpriseId) {
        JobFair jobFair = jobFairMapper.selectById(fairId);
        if (jobFair == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "job fair not found");
        }
        if (jobFair.getStatus() != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "job fair is not accepting registrations");
        }

        // Check capacity
        if (jobFair.getCurrentEnterprises() != null && jobFair.getMaxEnterprises() != null
                && jobFair.getCurrentEnterprises() >= jobFair.getMaxEnterprises()) {
            throw new BusinessException(ResultCode.JOB_FAIR_FULL);
        }

        // Check not already registered
        Long count = jobFairParticipantMapper.selectCount(
                new LambdaQueryWrapper<JobFairParticipant>()
                        .eq(JobFairParticipant::getFairId, fairId)
                        .eq(JobFairParticipant::getEnterpriseId, enterpriseId));
        if (count > 0) {
            throw new BusinessException(ResultCode.ALREADY_REGISTERED);
        }

        JobFairParticipant participant = new JobFairParticipant();
        participant.setFairId(fairId);
        participant.setEnterpriseId(enterpriseId);
        participant.setAuditStatus(0);
        jobFairParticipantMapper.insert(participant);

        jobFair.setCurrentEnterprises(jobFair.getCurrentEnterprises() + 1);
        jobFairMapper.updateById(jobFair);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditParticipant(Long participantId, Integer auditStatus) {
        JobFairParticipant participant = jobFairParticipantMapper.selectById(participantId);
        if (participant == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "participant not found");
        }
        participant.setAuditStatus(auditStatus);
        jobFairParticipantMapper.updateById(participant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerStudent(Long fairId, Long studentId) {
        JobFair jobFair = jobFairMapper.selectById(fairId);
        if (jobFair == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "job fair not found");
        }

        // Check student capacity
        if (jobFair.getCurrentStudents() != null && jobFair.getMaxStudents() != null
                && jobFair.getCurrentStudents() >= jobFair.getMaxStudents()) {
            throw new BusinessException(ResultCode.JOB_FAIR_FULL);
        }

        // Check not already registered
        Long count = jobFairRegistrationMapper.selectCount(
                new LambdaQueryWrapper<JobFairRegistration>()
                        .eq(JobFairRegistration::getFairId, fairId)
                        .eq(JobFairRegistration::getStudentId, studentId));
        if (count > 0) {
            throw new BusinessException(ResultCode.ALREADY_REGISTERED);
        }

        JobFairRegistration registration = new JobFairRegistration();
        registration.setFairId(fairId);
        registration.setStudentId(studentId);
        registration.setStatus(0);
        jobFairRegistrationMapper.insert(registration);

        jobFair.setCurrentStudents(jobFair.getCurrentStudents() + 1);
        jobFairMapper.updateById(jobFair);
    }
}

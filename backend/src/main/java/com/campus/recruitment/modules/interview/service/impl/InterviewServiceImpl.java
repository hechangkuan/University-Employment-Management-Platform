package com.campus.recruitment.modules.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.application.entity.Application;
import com.campus.recruitment.modules.application.mapper.ApplicationMapper;
import com.campus.recruitment.modules.interview.entity.Interview;
import com.campus.recruitment.modules.interview.mapper.InterviewMapper;
import com.campus.recruitment.modules.interview.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class InterviewServiceImpl implements InterviewService {

    private final InterviewMapper interviewMapper;
    private final ApplicationMapper applicationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void scheduleInterview(Long enterpriseId, Long applicationId, Integer type,
                                   LocalDateTime startTime, LocalDateTime endTime,
                                   String interviewer, String location, String meetingUrl) {
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND);
        }

        Interview interview = new Interview();
        interview.setApplicationId(applicationId);
        interview.setEnterpriseId(enterpriseId);
        interview.setStudentId(application.getStudentId());
        interview.setPositionId(application.getPositionId());
        interview.setType(type);
        interview.setStartTime(startTime);
        interview.setEndTime(endTime);
        interview.setInterviewer(interviewer);
        interview.setLocation(location);
        interview.setMeetingUrl(meetingUrl);
        interview.setStatus(0);
        interview.setRound(1);
        interviewMapper.insert(interview);

        // Update application status to interviewing
        application.setStatus(3);
        applicationMapper.updateById(application);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Interview> listStudentInterviews(Long studentId, Integer status, Page<Interview> page) {
        LambdaQueryWrapper<Interview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Interview::getStudentId, studentId);
        if (status != null) {
            wrapper.eq(Interview::getStatus, status);
        }
        wrapper.orderByDesc(Interview::getStartTime);
        return interviewMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Interview> listEnterpriseInterviews(Long enterpriseId, Integer status, Page<Interview> page) {
        LambdaQueryWrapper<Interview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Interview::getEnterpriseId, enterpriseId);
        if (status != null) {
            wrapper.eq(Interview::getStatus, status);
        }
        wrapper.orderByDesc(Interview::getStartTime);
        return interviewMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmInterview(Long interviewId, Long studentId) {
        Interview interview = interviewMapper.selectById(interviewId);
        if (interview == null) {
            throw new BusinessException(ResultCode.INTERVIEW_NOT_FOUND);
        }
        if (!interview.getStudentId().equals(studentId)) {
            throw new BusinessException(ResultCode.PERMISSION_DENIED);
        }
        interview.setStatus(1);
        interviewMapper.updateById(interview);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectInterview(Long interviewId, Long studentId, String reason) {
        Interview interview = interviewMapper.selectById(interviewId);
        if (interview == null) {
            throw new BusinessException(ResultCode.INTERVIEW_NOT_FOUND);
        }
        if (!interview.getStudentId().equals(studentId)) {
            throw new BusinessException(ResultCode.PERMISSION_DENIED);
        }
        interview.setStatus(3);
        interview.setRejectReason(reason);
        interviewMapper.updateById(interview);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitFeedback(Long interviewId, Integer result, String feedback) {
        Interview interview = interviewMapper.selectById(interviewId);
        if (interview == null) {
            throw new BusinessException(ResultCode.INTERVIEW_NOT_FOUND);
        }
        interview.setStatus(2);
        interview.setResult(result);
        interview.setFeedback(feedback);
        interviewMapper.updateById(interview);

        // Update application status based on interview result
        Application application = applicationMapper.selectById(interview.getApplicationId());
        if (application != null) {
            if (result == 1) {
                application.setStatus(4);
            } else {
                application.setStatus(6);
            }
            applicationMapper.updateById(application);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rateInterview(Long interviewId, Integer rating, String comment, Boolean isAnonymous) {
        Interview interview = interviewMapper.selectById(interviewId);
        if (interview == null) {
            throw new BusinessException(ResultCode.INTERVIEW_NOT_FOUND);
        }
        interview.setRating(rating);
        interview.setRatingComment(comment);
        interview.setIsAnonymous(isAnonymous != null && isAnonymous);
        interviewMapper.updateById(interview);
    }
}

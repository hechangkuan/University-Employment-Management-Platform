package com.campus.recruitment.modules.interview.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.modules.interview.entity.Interview;

import java.time.LocalDateTime;

public interface InterviewService {

    void scheduleInterview(Long enterpriseId, Long applicationId, Integer type,
                            LocalDateTime startTime, LocalDateTime endTime,
                            String interviewer, String location, String meetingUrl);

    Page<Interview> listStudentInterviews(Long studentId, Integer status, Page<Interview> page);

    Page<Interview> listEnterpriseInterviews(Long enterpriseId, Integer status, Page<Interview> page);

    void confirmInterview(Long interviewId, Long studentId);

    void rejectInterview(Long interviewId, Long studentId, String reason);

    void submitFeedback(Long interviewId, Integer result, String feedback);

    void rateInterview(Long interviewId, Integer rating, String comment, Boolean isAnonymous);
}

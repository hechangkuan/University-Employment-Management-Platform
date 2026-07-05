package com.campus.recruitment.modules.jobfair.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.modules.jobfair.entity.JobFair;

public interface JobFairService {

    Page<JobFair> listJobFairs(Integer type, Integer status, Page<JobFair> page);

    JobFair getJobFairDetail(Long fairId);

    void createJobFair(JobFair fair);

    void updateJobFairStatus(Long fairId, Integer status);

    void registerEnterprise(Long fairId, Long enterpriseId);

    void auditParticipant(Long participantId, Integer auditStatus);

    void registerStudent(Long fairId, Long studentId);
}

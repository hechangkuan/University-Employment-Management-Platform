package com.campus.recruitment.modules.assessment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.assessment.dto.AssessmentResultVO;
import com.campus.recruitment.modules.assessment.dto.AssessmentVO;
import com.campus.recruitment.modules.assessment.entity.Assessment;

import java.util.Map;

public interface AssessmentService {

    PageResult<AssessmentVO> listAssessments(Page<Assessment> page);

    PageResult<AssessmentVO> listAssessments(int page, int size);

    Map<String, Object> startAssessment(Long assessmentId);

    Map<String, Object> submitAssessment(Long assessmentId, Map<Long, String> answers);

    AssessmentResultVO getAssessmentResult(Long assessmentId);
}

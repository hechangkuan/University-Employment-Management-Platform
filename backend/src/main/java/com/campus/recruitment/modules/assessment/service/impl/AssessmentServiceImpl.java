package com.campus.recruitment.modules.assessment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.assessment.dto.AssessmentResultVO;
import com.campus.recruitment.modules.assessment.dto.AssessmentVO;
import com.campus.recruitment.modules.assessment.entity.Assessment;
import com.campus.recruitment.modules.assessment.entity.AssessmentQuestion;
import com.campus.recruitment.modules.assessment.entity.AssessmentResult;
import com.campus.recruitment.modules.assessment.mapper.AssessmentMapper;
import com.campus.recruitment.modules.assessment.mapper.AssessmentQuestionMapper;
import com.campus.recruitment.modules.assessment.mapper.AssessmentResultMapper;
import com.campus.recruitment.modules.assessment.service.AssessmentService;
import com.campus.recruitment.security.auth.UserContextHolder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentMapper assessmentMapper;
    private final AssessmentQuestionMapper assessmentQuestionMapper;
    private final AssessmentResultMapper assessmentResultMapper;
    private final ObjectMapper objectMapper;

    @Override
    public PageResult<AssessmentVO> listAssessments(Page<Assessment> page) {
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getStatus, 1)
                .orderByDesc(Assessment::getCreateTime);
        Page<Assessment> result = assessmentMapper.selectPage(page, wrapper);

        List<AssessmentVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<AssessmentVO> listAssessments(int page, int size) {
        Page<Assessment> pageObj = new Page<>(page, size);
        return this.listAssessments(pageObj);
    }

    @Override
    public Map<String, Object> startAssessment(Long assessmentId) {
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        Long userId = UserContextHolder.getUserId();

        LambdaQueryWrapper<AssessmentResult> resultWrapper = new LambdaQueryWrapper<>();
        resultWrapper.eq(AssessmentResult::getUserId, userId)
                .eq(AssessmentResult::getAssessmentId, assessmentId);
        AssessmentResult existingResult = assessmentResultMapper.selectOne(resultWrapper);
        if (existingResult != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("assessment", convertToVO(assessment));
            result.put("status", "completed");
            result.put("resultId", existingResult.getId());
            return result;
        }

        LambdaQueryWrapper<AssessmentQuestion> questionWrapper = new LambdaQueryWrapper<>();
        questionWrapper.eq(AssessmentQuestion::getAssessmentId, assessmentId)
                .orderByAsc(AssessmentQuestion::getSortOrder);
        List<AssessmentQuestion> questions = assessmentQuestionMapper.selectList(questionWrapper);

        List<Map<String, Object>> questionList = questions.stream().map(q -> {
            Map<String, Object> qMap = new HashMap<>();
            qMap.put("id", q.getId());
            qMap.put("questionContent", q.getQuestionContent());
            qMap.put("questionType", q.getQuestionType());
            try {
                if (q.getOptions() != null) {
                    List<String> options = objectMapper.readValue(q.getOptions(), List.class);
                    qMap.put("options", options);
                }
            } catch (JsonProcessingException e) {
                qMap.put("options", new ArrayList<>());
            }
            qMap.put("sortOrder", q.getSortOrder());
            return qMap;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("assessment", convertToVO(assessment));
        result.put("questions", questionList);
        result.put("status", "in_progress");

        return result;
    }

    @Override
    public Map<String, Object> submitAssessment(Long assessmentId, Map<Long, String> answers) {
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        Long userId = UserContextHolder.getUserId();

        LambdaQueryWrapper<AssessmentResult> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(AssessmentResult::getUserId, userId)
                .eq(AssessmentResult::getAssessmentId, assessmentId);
        AssessmentResult existing = assessmentResultMapper.selectOne(checkWrapper);
        if (existing != null) {
            throw new BusinessException(ResultCode.ASSESSMENT_ALREADY_COMPLETED);
        }

        LambdaQueryWrapper<AssessmentQuestion> questionWrapper = new LambdaQueryWrapper<>();
        questionWrapper.eq(AssessmentQuestion::getAssessmentId, assessmentId);
        List<AssessmentQuestion> questions = assessmentQuestionMapper.selectList(questionWrapper);

        int totalScore = 0;
        int maxScore = questions.stream().mapToInt(q -> {
            Integer score = q.getScore();
            return score != null ? score : 0;
        }).sum();

        for (AssessmentQuestion question : questions) {
            String userAnswer = answers.get(question.getId());
            if (userAnswer != null && !userAnswer.isEmpty()) {
                if ("A".equals(userAnswer) || "0".equals(userAnswer)) {
                    totalScore += question.getScore() != null ? question.getScore() : 0;
                }
            }
        }

        String answersJson;
        try {
            answersJson = objectMapper.writeValueAsString(answers);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ResultCode.JSON_PROCESSING_ERROR);
        }

        AssessmentResult result = new AssessmentResult();
        result.setUserId(userId);
        result.setAssessmentId(assessmentId);
        result.setAnswers(answersJson);
        result.setScore(totalScore);
        result.setCompleteDate(LocalDateTime.now());

        String resultText = generateResultText(totalScore, maxScore);
        result.setResult(resultText);

        assessmentResultMapper.insert(result);

        Map<String, Object> response = new HashMap<>();
        response.put("resultId", result.getId());
        response.put("score", totalScore);
        response.put("maxScore", maxScore);
        response.put("percentage", maxScore > 0 ? Math.round((double) totalScore / maxScore * 10000.0) / 100.0 : 0.0);
        response.put("result", resultText);
        response.put("completeDate", result.getCompleteDate());

        return response;
    }

    @Override
    public AssessmentResultVO getAssessmentResult(Long assessmentId) {
        Long userId = UserContextHolder.getUserId();

        LambdaQueryWrapper<AssessmentResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentResult::getUserId, userId)
                .eq(AssessmentResult::getAssessmentId, assessmentId);
        AssessmentResult result = assessmentResultMapper.selectOne(wrapper);

        if (result == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        Assessment assessment = assessmentMapper.selectById(assessmentId);

        List<Map<String, Object>> dimensions = new ArrayList<>();
        Map<String, Object> dimension = new HashMap<>();
        dimension.put("name", "Overall");
        dimension.put("score", result.getScore());
        dimension.put("description", result.getResult());
        dimensions.add(dimension);

        List<String> suggestedCareers = getSuggestedCareers(result.getScore());

        return AssessmentResultVO.builder()
                .assessmentName(assessment != null ? assessment.getName() : "Unknown")
                .completeDate(result.getCompleteDate())
                .dimensions(dimensions)
                .suggestedCareers(suggestedCareers)
                .build();
    }

    private AssessmentVO convertToVO(Assessment assessment) {
        return AssessmentVO.builder()
                .id(assessment.getId())
                .name(assessment.getName())
                .type(assessment.getType())
                .description(assessment.getDescription())
                .status(assessment.getStatus())
                .build();
    }

    private String generateResultText(int score, int maxScore) {
        if (maxScore == 0) return "No assessment data available";
        double percentage = (double) score / maxScore * 100;
        if (percentage >= 80) return "Excellent";
        if (percentage >= 60) return "Good";
        if (percentage >= 40) return "Average";
        return "Needs Improvement";
    }

    private List<String> getSuggestedCareers(int score) {
        List<String> careers = new ArrayList<>();
        if (score >= 80) {
            careers.add("Software Engineer");
            careers.add("Data Scientist");
            careers.add("Technical Manager");
        } else if (score >= 60) {
            careers.add("Junior Developer");
            careers.add("IT Support Specialist");
            careers.add("Quality Assurance Engineer");
        } else if (score >= 40) {
            careers.add("Technical Support");
            careers.add("IT Operations");
            careers.add("Entry-level Programmer");
        } else {
            careers.add("Explore different career paths");
            careers.add("Consider technical training programs");
            careers.add("Internship opportunities");
        }
        return careers;
    }
}

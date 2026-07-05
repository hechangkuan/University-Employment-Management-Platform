package com.campus.recruitment.modules.assessment.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.assessment.service.AssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "职业测评")
@RestController
@RequestMapping("/api/assessments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class AssessmentController {

    private final AssessmentService assessmentService;

    @GetMapping
    @Operation(summary = "分页查询测评问卷列表")
    public ApiResponse<PageResult<?>> listAssessments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(assessmentService.listAssessments(page, size));
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "开始测评")
    public ApiResponse<?> startAssessment(@PathVariable Long id) {
        return ApiResponse.success(assessmentService.startAssessment(id));
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交测评答案")
    public ApiResponse<?> submitAssessment(
            @PathVariable Long id,
            @RequestBody Map<Long, String> answers) {
        assessmentService.submitAssessment(id, answers);
        return ApiResponse.success();
    }

    @GetMapping("/{id}/result")
    @Operation(summary = "获取测评结果")
    public ApiResponse<?> getAssessmentResult(@PathVariable Long id) {
        return ApiResponse.success(assessmentService.getAssessmentResult(id));
    }
}

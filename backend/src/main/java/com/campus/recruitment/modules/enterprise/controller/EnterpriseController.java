package com.campus.recruitment.modules.enterprise.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.enterprise.dto.*;
import com.campus.recruitment.modules.interview.dto.BatchInterviewRequest;
import com.campus.recruitment.modules.enterprise.service.EnterpriseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "企业管理")
@RestController
@RequestMapping("/api/enterprise")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ENTERPRISE')")
public class EnterpriseController {

    private final EnterpriseService enterpriseService;

    // ========== 企业信息 ==========

    @GetMapping("/profile")
    @Operation(summary = "获取企业信息")
    public ApiResponse<?> getProfile() {
        return ApiResponse.success(enterpriseService.getProfile());
    }

    @PutMapping("/profile")
    @Operation(summary = "更新企业信息")
    public ApiResponse<?> updateProfile(@Valid @RequestBody EnterpriseUpdateRequest request) {
        return ApiResponse.success(enterpriseService.updateProfile(request));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "企业端首页仪表盘数据")
    public ApiResponse<?> getDashboard() {
        return ApiResponse.success(enterpriseService.getDashboard());
    }

    // ========== 职位管理 ==========

    @GetMapping("/positions")
    @Operation(summary = "分页查询企业职位列表")
    public ApiResponse<PageResult<?>> getPositions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(enterpriseService.getPositions(page, size, status));
    }

    @PostMapping("/positions")
    @Operation(summary = "创建职位")
    public ApiResponse<?> createPosition(@Valid @RequestBody PositionCreateRequest request) {
        return ApiResponse.success(enterpriseService.createPosition(request));
    }

    @PutMapping("/positions/{positionId}")
    @Operation(summary = "更新职位")
    public ApiResponse<?> updatePosition(
            @PathVariable Long positionId,
            @Valid @RequestBody PositionUpdateRequest request) {
        return ApiResponse.success(enterpriseService.updatePosition(positionId, request));
    }

    @PutMapping("/positions/{positionId}/offline")
    @Operation(summary = "下架职位")
    public ApiResponse<?> offlinePosition(@PathVariable Long positionId) {
        enterpriseService.offlinePosition(positionId);
        return ApiResponse.success();
    }

    @PutMapping("/positions/{positionId}/republish")
    @Operation(summary = "重新发布职位")
    public ApiResponse<?> republishPosition(@PathVariable Long positionId) {
        enterpriseService.republishPosition(positionId);
        return ApiResponse.success();
    }

    // ========== 投递管理 ==========

    @GetMapping("/applications")
    @Operation(summary = "分页查询投递列表")
    public ApiResponse<PageResult<?>> getApplications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long positionId,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(enterpriseService.getApplications(page, size, positionId, status));
    }

    @PutMapping("/applications/{applicationId}/status")
    @Operation(summary = "更新投递状态（筛选/通过/拒绝）")
    public ApiResponse<?> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestBody Map<String, Object> params) {
        enterpriseService.updateApplicationStatus(applicationId, params);
        return ApiResponse.success();
    }

    // ========== 面试管理 ==========

    @PostMapping("/interviews")
    @Operation(summary = "安排面试")
    public ApiResponse<?> scheduleInterview(@Valid @RequestBody InterviewScheduleRequest request) {
        return ApiResponse.success(enterpriseService.scheduleInterview(request));
    }

    @PostMapping("/interviews/batch")
    @Operation(summary = "批量安排面试")
    public ApiResponse<?> batchScheduleInterviews(@Valid @RequestBody BatchInterviewRequest request) {
        enterpriseService.batchScheduleInterviews(request);
        return ApiResponse.success();
    }

    @GetMapping("/interviews")
    @Operation(summary = "分页查询面试列表")
    public ApiResponse<PageResult<?>> getInterviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(enterpriseService.getInterviews(page, size, status));
    }

    @GetMapping("/interviews/calendar")
    @Operation(summary = "获取面试日历数据")
    public ApiResponse<?> getInterviewCalendar() {
        return ApiResponse.success(enterpriseService.getInterviewCalendar());
    }

    @PutMapping("/interviews/{id}/feedback")
    @Operation(summary = "提交面试反馈")
    public ApiResponse<?> submitInterviewFeedback(
            @PathVariable Long id,
            @RequestBody Map<String, Object> feedback) {
        enterpriseService.submitInterviewFeedback(id, feedback);
        return ApiResponse.success();
    }

    // ========== Offer管理 ==========

    @GetMapping("/offers")
    @Operation(summary = "分页查询Offer列表")
    public ApiResponse<PageResult<?>> getOffers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(enterpriseService.getOffers(page, size, status));
    }

    @PostMapping("/offers")
    @Operation(summary = "发送Offer")
    public ApiResponse<?> sendOffer(@Valid @RequestBody OfferSendRequest request) {
        return ApiResponse.success(enterpriseService.sendOffer(request));
    }

    // ========== 招聘计划 ==========

    @GetMapping("/recruit-plans")
    @Operation(summary = "分页查询招聘计划列表")
    public ApiResponse<PageResult<?>> getRecruitPlans(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(enterpriseService.getRecruitPlans(page, size));
    }

    @PostMapping("/recruit-plans")
    @Operation(summary = "创建招聘计划")
    public ApiResponse<?> createRecruitPlan(@Valid @RequestBody RecruitPlanRequest request) {
        return ApiResponse.success(enterpriseService.createRecruitPlan(request));
    }

    @PutMapping("/recruit-plans/{planId}")
    @Operation(summary = "更新招聘计划")
    public ApiResponse<?> updateRecruitPlan(
            @PathVariable Long planId,
            @Valid @RequestBody RecruitPlanRequest request) {
        return ApiResponse.success(enterpriseService.updateRecruitPlan(planId, request));
    }

    @DeleteMapping("/recruit-plans/{planId}")
    @Operation(summary = "删除招聘计划")
    public ApiResponse<?> deleteRecruitPlan(@PathVariable Long planId) {
        enterpriseService.deleteRecruitPlan(planId);
        return ApiResponse.success();
    }

    // ========== Offer模板 ==========

    @GetMapping("/offer-templates")
    @Operation(summary = "分页查询Offer模板列表")
    public ApiResponse<PageResult<?>> getOfferTemplates(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(enterpriseService.getOfferTemplates(page, size));
    }

    @PostMapping("/offer-templates")
    @Operation(summary = "创建Offer模板")
    public ApiResponse<?> createOfferTemplate(@Valid @RequestBody OfferTemplateRequest request) {
        return ApiResponse.success(enterpriseService.createOfferTemplate(request));
    }

    @PutMapping("/offer-templates/{templateId}")
    @Operation(summary = "更新Offer模板")
    public ApiResponse<?> updateOfferTemplate(
            @PathVariable Long templateId,
            @Valid @RequestBody OfferTemplateRequest request) {
        return ApiResponse.success(enterpriseService.updateOfferTemplate(templateId, request));
    }

    @DeleteMapping("/offer-templates/{templateId}")
    @Operation(summary = "删除Offer模板")
    public ApiResponse<?> deleteOfferTemplate(@PathVariable Long templateId) {
        enterpriseService.deleteOfferTemplate(templateId);
        return ApiResponse.success();
    }

    // ========== 招聘会 ==========

    @PostMapping("/job-fairs/{fairId}/register")
    @Operation(summary = "报名参加招聘会")
    public ApiResponse<?> registerJobFair(@PathVariable Long fairId) {
        enterpriseService.registerJobFair(fairId);
        return ApiResponse.success();
    }

    // ========== 校企合作 ==========

    @GetMapping("/cooperations")
    @Operation(summary = "分页查询校企合作列表")
    public ApiResponse<PageResult<?>> getCooperations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(enterpriseService.getCooperations(page, size));
    }

    @PostMapping("/cooperations")
    @Operation(summary = "申请校企合作")
    public ApiResponse<?> applyCooperation(@Valid @RequestBody CooperationApplyRequest request) {
        return ApiResponse.success(enterpriseService.applyCooperation(request));
    }
}

package com.campus.recruitment.modules.audit.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.audit.dto.*;
import com.campus.recruitment.modules.audit.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "就业办管理")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN_OFFICE', 'SUPER_ADMIN')")
public class AdminController {

    private final AuditService auditService;

    // ========== 审核管理 ==========

    @GetMapping("/audit/enterprises")
    @Operation(summary = "分页查询待审核企业列表")
    public ApiResponse<PageResult<?>> getPendingEnterprises(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(auditService.getPendingEnterprises(page, size));
    }

    @PutMapping("/audit/enterprises/{enterpriseId}")
    @Operation(summary = "审核企业（通过/驳回）")
    public ApiResponse<?> auditEnterprise(
            @PathVariable Long enterpriseId,
            @Valid @RequestBody AuditRequest request) {
        auditService.auditEnterprise(enterpriseId, request);
        return ApiResponse.success();
    }

    @GetMapping("/audit/positions")
    @Operation(summary = "分页查询待审核职位列表")
    public ApiResponse<PageResult<?>> getPendingPositions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(auditService.getPendingPositions(page, size));
    }

    @PutMapping("/audit/positions/{positionId}")
    @Operation(summary = "审核职位（通过/驳回）")
    public ApiResponse<?> auditPosition(
            @PathVariable Long positionId,
            @Valid @RequestBody AuditRequest request) {
        auditService.auditPosition(positionId, request);
        return ApiResponse.success();
    }

    @GetMapping("/audit/records")
    @Operation(summary = "分页查询审核日志")
    public ApiResponse<PageResult<?>> getAuditRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam String targetType,
            @RequestParam(required = false) Long targetId) {
        return ApiResponse.success(auditService.getAuditRecords(page, size, targetType, targetId));
    }

    // ========== 数据分析 ==========

    @GetMapping("/analytics/dashboard")
    @Operation(summary = "获取就业概况统计")
    public ApiResponse<?> getAnalyticsDashboard() {
        return ApiResponse.success(auditService.getAnalyticsDashboard());
    }

    @GetMapping("/analytics/employment-rate")
    @Operation(summary = "获取就业率统计")
    public ApiResponse<?> getEmploymentRate(
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) String grade) {
        return ApiResponse.success(auditService.getEmploymentRate(collegeId, majorId, grade));
    }

    @GetMapping("/analytics/destination-distribution")
    @Operation(summary = "获取毕业去向分布")
    public ApiResponse<?> getDestinationDistribution(
            @RequestParam String year,
            @RequestParam(defaultValue = "industry") String groupBy) {
        return ApiResponse.success(auditService.getDestinationDistribution(year, groupBy));
    }

    @GetMapping("/analytics/salary-distribution")
    @Operation(summary = "获取薪资分布统计")
    public ApiResponse<?> getSalaryDistribution(
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long majorId) {
        return ApiResponse.success(auditService.getSalaryDistribution(collegeId, majorId));
    }

    @GetMapping("/analytics/trend")
    @Operation(summary = "获取就业趋势数据")
    public ApiResponse<?> getTrend(
            @RequestParam Integer startYear,
            @RequestParam Integer endYear) {
        return ApiResponse.success(auditService.getTrend(startYear, endYear));
    }

    @GetMapping("/analytics/export")
    @Operation(summary = "导出就业分析报告")
    public ApiResponse<?> exportReport(
            @RequestParam String type,
            @RequestParam(defaultValue = "excel") String format) {
        return ApiResponse.success(auditService.exportReport(type, format));
    }

    @PostMapping("/analytics/generate-report")
    @Operation(summary = "生成年度就业质量报告")
    public ApiResponse<?> generateAnnualReport(@RequestParam Integer year) {
        return ApiResponse.success(auditService.generateAnnualReport(year));
    }

    // ========== 招聘会管理 ==========

    @PostMapping("/job-fairs")
    @Operation(summary = "创建招聘会")
    public ApiResponse<?> createJobFair(@Valid @RequestBody JobFairCreateRequest request) {
        return ApiResponse.success(auditService.createJobFair(request));
    }

    @PutMapping("/job-fairs/{fairId}/status")
    @Operation(summary = "更新招聘会状态（发布/取消/结束）")
    public ApiResponse<?> updateJobFairStatus(
            @PathVariable Long fairId,
            @RequestBody Map<String, Integer> params) {
        auditService.updateJobFairStatus(fairId, params);
        return ApiResponse.success();
    }

    @PutMapping("/job-fairs/{fairId}/participants/{participantId}/audit")
    @Operation(summary = "审核招聘会参与方")
    public ApiResponse<?> auditParticipant(
            @PathVariable Long fairId,
            @PathVariable Long participantId,
            @RequestBody Map<String, Object> params) {
        auditService.auditParticipant(fairId, participantId, params);
        return ApiResponse.success();
    }

    // ========== 公告管理 ==========

    @PostMapping("/announcements")
    @Operation(summary = "创建公告")
    public ApiResponse<?> createAnnouncement(@Valid @RequestBody AnnouncementRequest request) {
        return ApiResponse.success(auditService.createAnnouncement(request));
    }

    @PutMapping("/announcements/{id}")
    @Operation(summary = "更新公告")
    public ApiResponse<?> updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestBody AnnouncementRequest request) {
        return ApiResponse.success(auditService.updateAnnouncement(id, request));
    }

    @PutMapping("/announcements/{id}/top")
    @Operation(summary = "置顶/取消置顶公告")
    public ApiResponse<?> toggleAnnouncementTop(@PathVariable Long id) {
        auditService.toggleAnnouncementTop(id);
        return ApiResponse.success();
    }

    @PutMapping("/announcements/{id}/offline")
    @Operation(summary = "下架公告")
    public ApiResponse<?> offlineAnnouncement(@PathVariable Long id) {
        auditService.offlineAnnouncement(id);
        return ApiResponse.success();
    }

    // ========== 校企合作审核 ==========

    @GetMapping("/cooperations")
    @Operation(summary = "分页查询校企合作列表")
    public ApiResponse<PageResult<?>> getCooperations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(auditService.getCooperations(page, size, status));
    }

    @PutMapping("/cooperations/{coopId}/audit")
    @Operation(summary = "审核校企合作申请")
    public ApiResponse<?> auditCooperation(
            @PathVariable Long coopId,
            @Valid @RequestBody AuditRequest request) {
        auditService.auditCooperation(coopId, request);
        return ApiResponse.success();
    }

    // ========== 系统通知 ==========

    @PostMapping("/notifications/send")
    @Operation(summary = "发送系统通知（全员或指定用户）")
    public ApiResponse<?> sendSystemNotification(@Valid @RequestBody SystemNotificationRequest request) {
        auditService.sendSystemNotification(request);
        return ApiResponse.success();
    }
}

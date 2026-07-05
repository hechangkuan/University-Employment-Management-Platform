package com.campus.recruitment.modules.position.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.position.service.PositionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "岗位浏览(公开)")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PublicController {

    private final PositionService positionService;

    @GetMapping("/positions")
    @Operation(summary = "分页搜索查询岗位列表（支持多条件筛选）")
    public ApiResponse<PageResult<?>> searchPositions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam Map<String, String> allParams) {
        return ApiResponse.success(positionService.searchPositions(page, size, allParams));
    }

    @GetMapping("/positions/recommended")
    @Operation(summary = "获取推荐岗位列表")
    public ApiResponse<?> getRecommendedPositions() {
        return ApiResponse.success(positionService.getRecommendedPositions());
    }

    @GetMapping("/positions/smart-recommend")
    @Operation(summary = "智能推荐岗位（需学生登录）")
    public ApiResponse<?> getSmartRecommendations() {
        return ApiResponse.success(positionService.getSmartRecommendations());
    }

    @GetMapping("/positions/{id}")
    @Operation(summary = "获取岗位详情")
    public ApiResponse<?> getPositionDetail(@PathVariable Long id) {
        return ApiResponse.success(positionService.getPositionDetail(id));
    }

    @GetMapping("/position-categories")
    @Operation(summary = "获取岗位分类列表")
    public ApiResponse<?> getPositionCategories() {
        return ApiResponse.success(positionService.getPositionCategories());
    }

    @GetMapping("/enterprise/{enterpriseId}/public")
    @Operation(summary = "获取企业公开信息")
    public ApiResponse<?> getEnterprisePublicInfo(@PathVariable Long enterpriseId) {
        return ApiResponse.success(positionService.getEnterprisePublicInfo(enterpriseId));
    }

    @GetMapping("/job-fairs")
    @Operation(summary = "获取招聘会列表")
    public ApiResponse<?> getJobFairs() {
        return ApiResponse.success(positionService.getJobFairs());
    }

    @GetMapping("/job-fairs/{fairId}")
    @Operation(summary = "获取招聘会详情")
    public ApiResponse<?> getJobFairDetail(@PathVariable Long fairId) {
        return ApiResponse.success(positionService.getJobFairDetail(fairId));
    }

    @GetMapping("/announcements")
    @Operation(summary = "分页查询公告列表")
    public ApiResponse<PageResult<?>> getAnnouncements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(positionService.getAnnouncements(page, size));
    }

    @GetMapping("/announcements/{id}")
    @Operation(summary = "获取公告详情")
    public ApiResponse<?> getAnnouncementDetail(@PathVariable Long id) {
        return ApiResponse.success(positionService.getAnnouncementDetail(id));
    }
}

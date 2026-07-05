package com.campus.recruitment.modules.student.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.student.dto.EmploymentDestinationRequest;
import com.campus.recruitment.modules.student.dto.InterviewRatingRequest;
import com.campus.recruitment.modules.student.dto.StudentProfileUpdateRequest;
import com.campus.recruitment.modules.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "学生端")
@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final StudentService studentService;

    // ========== 个人中心 ==========

    @GetMapping("/profile")
    @Operation(summary = "获取学生个人档案")
    public ApiResponse<?> getProfile() {
        return ApiResponse.success(studentService.getProfile());
    }

    @PutMapping("/profile")
    @Operation(summary = "更新学生个人档案")
    public ApiResponse<?> updateProfile(@Valid @RequestBody StudentProfileUpdateRequest request) {
        studentService.updateProfile(request);
        return ApiResponse.success();
    }

    @GetMapping("/dashboard")
    @Operation(summary = "学生端首页仪表盘数据")
    public ApiResponse<?> getDashboard() {
        return ApiResponse.success(studentService.getDashboard());
    }

    @PostMapping("/employment-destination")
    @Operation(summary = "登记毕业去向")
    public ApiResponse<?> registerEmploymentDestination(@Valid @RequestBody EmploymentDestinationRequest request) {
        studentService.registerEmploymentDestination(request);
        return ApiResponse.success();
    }

    // ========== 收藏夹 ==========

    @GetMapping("/bookmarks")
    @Operation(summary = "分页查询收藏的职位列表")
    public ApiResponse<PageResult<?>> getBookmarks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(studentService.getBookmarks(page, size));
    }

    @PostMapping("/bookmarks/{positionId}")
    @Operation(summary = "收藏职位")
    public ApiResponse<?> addBookmark(@PathVariable Long positionId) {
        studentService.addBookmark(positionId);
        return ApiResponse.success();
    }

    @DeleteMapping("/bookmarks/{positionId}")
    @Operation(summary = "取消收藏职位")
    public ApiResponse<?> removeBookmark(@PathVariable Long positionId) {
        studentService.removeBookmark(positionId);
        return ApiResponse.success();
    }

    // ========== 投递管理 ==========

    @GetMapping("/applications")
    @Operation(summary = "分页查询我的投递记录")
    public ApiResponse<PageResult<?>> getApplications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(studentService.getApplications(page, size, status));
    }

    @PutMapping("/applications/{applicationId}/withdraw")
    @Operation(summary = "撤回投递")
    public ApiResponse<?> withdrawApplication(@PathVariable Long applicationId) {
        studentService.withdrawApplication(applicationId);
        return ApiResponse.success();
    }

    // ========== 面试管理 ==========

    @GetMapping("/interviews")
    @Operation(summary = "分页查询我的面试列表")
    public ApiResponse<PageResult<?>> getInterviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(studentService.getInterviews(page, size, status));
    }

    @GetMapping("/interviews/calendar")
    @Operation(summary = "获取面试日历数据")
    public ApiResponse<?> getInterviewCalendar(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ApiResponse.success(studentService.getInterviewCalendar(startDate, endDate));
    }

    @PutMapping("/interviews/{id}/confirm")
    @Operation(summary = "确认参加面试")
    public ApiResponse<?> confirmInterview(@PathVariable Long id) {
        studentService.confirmInterview(id);
        return ApiResponse.success();
    }

    @PutMapping("/interviews/{id}/reject")
    @Operation(summary = "拒绝面试")
    public ApiResponse<?> rejectInterview(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        studentService.rejectInterview(id, reason);
        return ApiResponse.success();
    }

    @PostMapping("/interviews/{id}/rating")
    @Operation(summary = "评价面试")
    public ApiResponse<?> rateInterview(
            @PathVariable Long id,
            @Valid @RequestBody InterviewRatingRequest request) {
        studentService.rateInterview(id, request);
        return ApiResponse.success();
    }

    // ========== Offer管理 ==========

    @GetMapping("/offers")
    @Operation(summary = "分页查询我的Offer列表")
    public ApiResponse<PageResult<?>> getOffers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status) {
        return ApiResponse.success(studentService.getOffers(page, size, status));
    }

    @PutMapping("/offers/{offerId}/accept")
    @Operation(summary = "接受Offer")
    public ApiResponse<?> acceptOffer(@PathVariable Long offerId) {
        studentService.acceptOffer(offerId);
        return ApiResponse.success();
    }

    @PutMapping("/offers/{offerId}/reject")
    @Operation(summary = "拒绝Offer")
    public ApiResponse<?> rejectOffer(
            @PathVariable Long offerId,
            @RequestParam(required = false) String reason) {
        studentService.rejectOffer(offerId, reason);
        return ApiResponse.success();
    }

    @PostMapping("/offers/compare")
    @Operation(summary = "对比多个Offer")
    public ApiResponse<?> compareOffers(@RequestBody List<Long> offerIds) {
        return ApiResponse.success(studentService.compareOffers(offerIds));
    }

    // ========== 招聘会 ==========

    @PostMapping("/job-fairs/{fairId}/register")
    @Operation(summary = "报名参加招聘会")
    public ApiResponse<?> registerJobFair(@PathVariable Long fairId) {
        studentService.registerJobFair(fairId);
        return ApiResponse.success();
    }
}

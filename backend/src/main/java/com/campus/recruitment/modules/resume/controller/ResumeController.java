package com.campus.recruitment.modules.resume.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.resume.dto.*;
import com.campus.recruitment.modules.resume.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Tag(name = "简历管理")
@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class ResumeController {

    private final ResumeService resumeService;

    @GetMapping
    @Operation(summary = "分页查询简历列表")
    public ApiResponse<PageResult<?>> listResumes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(resumeService.listResumes(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取简历详情")
    public ApiResponse<?> getResume(@PathVariable Long id) {
        return ApiResponse.success(resumeService.getResume(id));
    }

    @PostMapping
    @Operation(summary = "创建简历")
    public ApiResponse<?> createResume(@Valid @RequestBody ResumeCreateRequest request) {
        return ApiResponse.success(resumeService.createResume(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新简历")
    public ApiResponse<?> updateResume(
            @PathVariable Long id,
            @Valid @RequestBody ResumeUpdateRequest request) {
        resumeService.updateResume(id, request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/default")
    @Operation(summary = "设为默认简历")
    public ApiResponse<?> setDefault(@PathVariable Long id) {
        resumeService.setDefault(id);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除简历")
    public ApiResponse<?> deleteResume(@PathVariable Long id) {
        resumeService.deleteResume(id);
        return ApiResponse.success();
    }

    // ========== 教育经历 ==========

    @PostMapping("/{id}/educations")
    @Operation(summary = "添加教育经历")
    public ApiResponse<?> addEducation(
            @PathVariable Long id,
            @Valid @RequestBody EducationRequest request) {
        resumeService.addEducation(id, request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/educations/{eduId}")
    @Operation(summary = "更新教育经历")
    public ApiResponse<?> updateEducation(
            @PathVariable Long id,
            @PathVariable Long eduId,
            @Valid @RequestBody EducationRequest request) {
        resumeService.updateEducation(id, eduId, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}/educations/{eduId}")
    @Operation(summary = "删除教育经历")
    public ApiResponse<?> deleteEducation(
            @PathVariable Long id,
            @PathVariable Long eduId) {
        resumeService.deleteEducation(id, eduId);
        return ApiResponse.success();
    }

    // ========== 工作/实习经历 ==========

    @PostMapping("/{id}/experiences")
    @Operation(summary = "添加工作/实习经历")
    public ApiResponse<?> addExperience(
            @PathVariable Long id,
            @Valid @RequestBody ExperienceRequest request) {
        resumeService.addExperience(id, request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/experiences/{expId}")
    @Operation(summary = "更新工作/实习经历")
    public ApiResponse<?> updateExperience(
            @PathVariable Long id,
            @PathVariable Long expId,
            @Valid @RequestBody ExperienceRequest request) {
        resumeService.updateExperience(id, expId, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}/experiences/{expId}")
    @Operation(summary = "删除工作/实习经历")
    public ApiResponse<?> deleteExperience(
            @PathVariable Long id,
            @PathVariable Long expId) {
        resumeService.deleteExperience(id, expId);
        return ApiResponse.success();
    }

    // ========== 项目经历 ==========

    @PostMapping("/{id}/projects")
    @Operation(summary = "添加项目经历")
    public ApiResponse<?> addProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequest request) {
        resumeService.addProject(id, request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/projects/{projId}")
    @Operation(summary = "更新项目经历")
    public ApiResponse<?> updateProject(
            @PathVariable Long id,
            @PathVariable Long projId,
            @Valid @RequestBody ProjectRequest request) {
        resumeService.updateProject(id, projId, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}/projects/{projId}")
    @Operation(summary = "删除项目经历")
    public ApiResponse<?> deleteProject(
            @PathVariable Long id,
            @PathVariable Long projId) {
        resumeService.deleteProject(id, projId);
        return ApiResponse.success();
    }

    // ========== 技能标签 ==========

    @PutMapping("/{id}/skills")
    @Operation(summary = "更新技能标签")
    public ApiResponse<?> updateSkills(
            @PathVariable Long id,
            @RequestBody Map<String, List<String>> skills) {
        resumeService.updateSkills(id, skills.get("skills"));
        return ApiResponse.success();
    }

    // ========== 其他 ==========

    @GetMapping("/{id}/completeness")
    @Operation(summary = "获取简历完整度")
    public ApiResponse<?> getCompleteness(@PathVariable Long id) {
        return ApiResponse.success(resumeService.getCompleteness(id));
    }

    @PostMapping(value = "/ocr-parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "OCR识别解析简历（上传文件）")
    public ApiResponse<?> ocrParse(@RequestParam MultipartFile file) {
        return ApiResponse.success(resumeService.ocrParse(file));
    }

    @GetMapping("/{id}/export-pdf")
    @Operation(summary = "导出简历为PDF")
    public ApiResponse<?> exportPdf(@PathVariable Long id) {
        return ApiResponse.success(resumeService.exportPdf(id));
    }
}

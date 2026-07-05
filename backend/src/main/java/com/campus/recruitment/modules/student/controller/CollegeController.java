package com.campus.recruitment.modules.student.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.modules.student.entity.College;
import com.campus.recruitment.modules.student.entity.Major;
import com.campus.recruitment.modules.student.mapper.CollegeMapper;
import com.campus.recruitment.modules.student.mapper.MajorMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "学院专业查询(公开)")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CollegeController {

    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;

    @GetMapping("/colleges")
    @Operation(summary = "获取学院列表")
    public ApiResponse<List<College>> getColleges() {
        return ApiResponse.success(collegeMapper.selectList(null));
    }

    @GetMapping("/majors")
    @Operation(summary = "获取专业列表，可选按学院ID筛选")
    public ApiResponse<List<Major>> getMajors(
            @RequestParam(required = false) Long collegeId) {
        if (collegeId != null) {
            return ApiResponse.success(majorMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Major>()
                            .eq(Major::getCollegeId, collegeId)));
        }
        return ApiResponse.success(majorMapper.selectList(null));
    }
}

package com.campus.recruitment.modules.file.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.modules.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件管理")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传文件")
    public ApiResponse<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String bucket) {
        return ApiResponse.success(fileService.uploadFile(file, bucket));
    }

    @GetMapping("/presigned-url")
    @Operation(summary = "获取文件的预签名访问URL")
    public ApiResponse<?> getPresignedUrl(
            @RequestParam String fileUrl,
            @RequestParam(defaultValue = "3600") long expires) {
        return ApiResponse.success(fileService.getPresignedUrl(fileUrl, expires));
    }
}

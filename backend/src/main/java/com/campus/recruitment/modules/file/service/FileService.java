package com.campus.recruitment.modules.file.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface FileService {

    Map<String, Object> uploadFile(MultipartFile file, String bucket);

    String getPresignedUrl(String fileUrl, long expires);
}

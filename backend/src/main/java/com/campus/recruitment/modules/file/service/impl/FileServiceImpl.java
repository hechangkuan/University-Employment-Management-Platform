package com.campus.recruitment.modules.file.service.impl;

import com.campus.recruitment.modules.file.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.upload-path:/data/upload}")
    private String uploadPath;

    @Override
    public Map<String, Object> uploadFile(MultipartFile file, String bucket) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        String dir = bucket != null ? bucket : "general";

        try {
            Path uploadDir = Paths.get(uploadPath, dir);
            Files.createDirectories(uploadDir);

            Path targetPath = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath);

            String fileUrl = "/files/" + dir + "/" + fileName;
            long fileSize = file.getSize();

            Map<String, Object> result = new HashMap<>();
            result.put("fileName", originalFilename);
            result.put("fileUrl", fileUrl);
            result.put("fileSize", fileSize);
            result.put("fileId", UUID.randomUUID().toString().substring(0, 8));

            log.info("File uploaded: {} -> {}", originalFilename, fileUrl);
            return result;
        } catch (IOException e) {
            log.error("File upload failed: {}", e.getMessage());
            throw new RuntimeException("File upload failed", e);
        }
    }

    @Override
    public String getPresignedUrl(String fileUrl, long expires) {
        // In production, generate MinIO presigned URL. For dev, just return the URL.
        return fileUrl;
    }
}

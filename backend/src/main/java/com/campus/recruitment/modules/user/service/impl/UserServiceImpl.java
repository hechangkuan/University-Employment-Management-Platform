package com.campus.recruitment.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.user.dto.UserProfileUpdateRequest;
import com.campus.recruitment.modules.user.dto.UserProfileVO;
import com.campus.recruitment.modules.user.entity.SysUser;
import com.campus.recruitment.modules.user.mapper.SysUserMapper;
import com.campus.recruitment.modules.user.service.UserService;
import com.campus.recruitment.security.auth.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;

    @Override
    @Transactional(readOnly = true)
    public SysUser getUserById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileVO getCurrentUser() {
        Long userId = UserContextHolder.getUserId();
        SysUser user = getUserById(userId);
        return UserProfileVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .phone(user.getPhone())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .roleType(user.getRoleType())
                .createTime(user.getCreateTime())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UserProfileUpdateRequest req) {
        Long userId = UserContextHolder.getUserId();
        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", userId);
        if (req.getRealName() != null) {
            updateWrapper.set("real_name", req.getRealName());
        }
        if (req.getPhone() != null) {
            updateWrapper.set("phone", req.getPhone());
        }
        if (req.getEmail() != null) {
            updateWrapper.set("email", req.getEmail());
        }
        sysUserMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String uploadAvatar(MultipartFile file) {
        Long userId = UserContextHolder.getUserId();

        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "Upload file cannot be empty");
        }

        String contentType = file.getContentType();
        if (contentType == null ||
                (!contentType.contains("jpg") &&
                 !contentType.contains("jpeg") &&
                 !contentType.contains("png") &&
                 !contentType.contains("webp"))) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_ALLOWED);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID() + extension;

        String uploadDir = System.getProperty("user.dir")
                + File.separator + "uploads"
                + File.separator + "avatars";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        Path targetPath = Paths.get(uploadDir, filename);
        try {
            Files.copy(file.getInputStream(), targetPath);
        } catch (IOException e) {
            log.error("Failed to upload avatar file: {}", e.getMessage(), e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "File upload failed");
        }

        String avatarUrl = "/uploads/avatars/" + filename;

        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", userId).set("avatar", avatarUrl);
        sysUserMapper.update(null, updateWrapper);

        return avatarUrl;
    }
}

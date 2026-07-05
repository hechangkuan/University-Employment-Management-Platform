package com.campus.recruitment.modules.user.service;

import com.campus.recruitment.modules.user.dto.UserProfileUpdateRequest;
import com.campus.recruitment.modules.user.dto.UserProfileVO;
import com.campus.recruitment.modules.user.entity.SysUser;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    SysUser getUserById(Long id);

    UserProfileVO getCurrentUser();

    void updateProfile(UserProfileUpdateRequest req);

    String uploadAvatar(MultipartFile file);
}

package com.campus.recruitment.modules.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.auth.dto.*;
import com.campus.recruitment.modules.auth.service.AuthService;
import com.campus.recruitment.modules.enterprise.entity.Enterprise;
import com.campus.recruitment.modules.enterprise.mapper.EnterpriseMapper;
import com.campus.recruitment.modules.student.entity.Student;
import com.campus.recruitment.modules.student.mapper.StudentMapper;
import com.campus.recruitment.modules.user.entity.SysUser;
import com.campus.recruitment.modules.user.mapper.SysUserMapper;
import com.campus.recruitment.security.auth.UserContextHolder;
import com.campus.recruitment.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final StudentMapper studentMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse register(RegisterRequest req) {
        if ("student".equals(req.getUserType())) {
            RegisterStudentRequest studentReq = new RegisterStudentRequest();
            studentReq.setUsername(req.getUsername());
            studentReq.setPassword(req.getPassword());
            studentReq.setConfirmPassword(req.getConfirmPassword());
            studentReq.setRealName(req.getRealName());
            studentReq.setPhone(req.getPhone());
            studentReq.setEmail(req.getEmail());
            studentReq.setStudentNo(req.getStudentNo());
            studentReq.setCollegeId(req.getCollegeId());
            studentReq.setMajorId(req.getMajorId());
            studentReq.setGrade(req.getGrade());
            studentReq.setEnrollmentYear(req.getEnrollmentYear());
            return registerStudent(studentReq);
        } else if ("enterprise".equals(req.getUserType())) {
            RegisterEnterpriseRequest enterpriseReq = new RegisterEnterpriseRequest();
            enterpriseReq.setUsername(req.getUsername());
            enterpriseReq.setPassword(req.getPassword());
            enterpriseReq.setConfirmPassword(req.getConfirmPassword());
            enterpriseReq.setRealName(req.getRealName());
            enterpriseReq.setCompanyName(req.getCompanyName());
            enterpriseReq.setCreditCode(req.getCreditCode());
            enterpriseReq.setContactName(req.getContactName());
            enterpriseReq.setContactPhone(req.getContactPhone());
            enterpriseReq.setLicenseUrl(req.getLicenseUrl());
            return registerEnterprise(enterpriseReq);
        } else {
            throw new BusinessException(ResultCode.VALIDATION_FAILED, "Invalid user type: " + req.getUserType());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse registerStudent(RegisterStudentRequest req) {
        // Validate passwords match
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new BusinessException(ResultCode.VALIDATION_FAILED, "Passwords do not match");
        }

        // Check username uniqueness
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, req.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.DUPLICATE_USERNAME);
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(req.getPassword());

        // Create SysUser
        SysUser sysUser = new SysUser();
        sysUser.setUsername(req.getUsername());
        sysUser.setPassword(encodedPassword);
        sysUser.setRealName(req.getRealName());
        sysUser.setPhone(req.getPhone());
        sysUser.setEmail(req.getEmail());
        sysUser.setRoleType(1);
        sysUser.setStatus(1);
        sysUserMapper.insert(sysUser);

        // Create Student
        Student student = new Student();
        student.setUserId(sysUser.getId());
        student.setStudentNo(req.getStudentNo());
        student.setCollegeId(req.getCollegeId());
        student.setMajorId(req.getMajorId());
        student.setGrade(req.getGrade());
        student.setEnrollmentYear(req.getEnrollmentYear());
        studentMapper.insert(student);

        // Generate JWT tokens
        String accessToken = jwtTokenProvider.generateAccessToken(sysUser.getId(), sysUser.getUsername(), sysUser.getRoleType());
        String refreshToken = jwtTokenProvider.generateRefreshToken(sysUser.getId());
        Long expiresIn = jwtTokenProvider.getAccessTokenExpire();

        // Build user info
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", sysUser.getId());
        userInfo.put("username", sysUser.getUsername());
        userInfo.put("realName", sysUser.getRealName());
        userInfo.put("roleType", sysUser.getRoleType());
        userInfo.put("avatar", sysUser.getAvatar());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .userInfo(userInfo)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse registerEnterprise(RegisterEnterpriseRequest req) {
        // Validate passwords match
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new BusinessException(ResultCode.VALIDATION_FAILED, "Passwords do not match");
        }

        // Check username uniqueness
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, req.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.DUPLICATE_USERNAME);
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(req.getPassword());

        // Create SysUser
        SysUser sysUser = new SysUser();
        sysUser.setUsername(req.getUsername());
        sysUser.setPassword(encodedPassword);
        sysUser.setRealName(req.getRealName());
        sysUser.setRoleType(2);
        sysUser.setStatus(1);
        sysUserMapper.insert(sysUser);

        // Create Enterprise
        Enterprise enterprise = new Enterprise();
        enterprise.setUserId(sysUser.getId());
        enterprise.setCompanyName(req.getCompanyName());
        enterprise.setCreditCode(req.getCreditCode());
        enterprise.setContactName(req.getContactName());
        enterprise.setContactPhone(req.getContactPhone());
        enterprise.setLicenseUrl(req.getLicenseUrl());
        enterprise.setAuditStatus(0);
        enterpriseMapper.insert(enterprise);

        // Generate JWT tokens
        String accessToken = jwtTokenProvider.generateAccessToken(sysUser.getId(), sysUser.getUsername(), sysUser.getRoleType());
        String refreshToken = jwtTokenProvider.generateRefreshToken(sysUser.getId());
        Long expiresIn = jwtTokenProvider.getAccessTokenExpire();

        // Build user info
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", sysUser.getId());
        userInfo.put("username", sysUser.getUsername());
        userInfo.put("realName", sysUser.getRealName());
        userInfo.put("roleType", sysUser.getRoleType());
        userInfo.put("avatar", sysUser.getAvatar());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .userInfo(userInfo)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest req) {
        // Find user by username
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, req.getUsername()));

        if (user == null) {
            throw new BusinessException(ResultCode.INVALID_CREDENTIALS);
        }

        // Verify password
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.INVALID_CREDENTIALS);
        }

        // Check account status
        if (user.getStatus() != 1) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // Update login info
        user.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        // Generate JWT tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(), user.getRoleType());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());
        Long expiresIn = jwtTokenProvider.getAccessTokenExpire();

        // Build user info map
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("roleType", user.getRoleType());
        userInfo.put("avatar", user.getAvatar());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .userInfo(userInfo)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse refreshToken(String refreshToken) {
        // Validate the refresh token
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        // Get user ID from token
        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);

        // Get user info for generating new token
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // Generate new access token
        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(), user.getRoleType());
        Long expiresIn = jwtTokenProvider.getAccessTokenExpire();

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .expiresIn(expiresIn)
                .build();
    }

    @Override
    public TokenResponse refresh(RefreshTokenRequest req) {
        return refreshToken(req.getRefreshToken());
    }

    @Override
    public void logout() {
        // Clear security context if needed; currently just log the event
        log.info("User logout requested");
    }

    @Override
    public void sendCaptcha(CaptchaRequest req) {
        sendVerificationCode(req.getTarget(), req.getType());
    }

    @Override
    public void sendVerificationCode(String target, String type) {
        // Validate target format
        boolean isValid = target.contains("@") || target.matches("\\d{11}");
        log.info("Send verification code request: target={}, type={}, isValid={}", target, type, isValid);
        if (!isValid) {
            throw new BusinessException(ResultCode.VALIDATION_FAILED, "Invalid phone number or email format");
        }
        // In production, integrate with SMS/email service here
        // For development, always succeed (verification code: 123456)
        log.info("Verification code sent successfully (dev mode)");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forgotPassword(ForgotPasswordRequest req) {
        // Find user by username
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, req.getUsername()));

        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // Encode and set new password
        String encodedPassword = passwordEncoder.encode(req.getNewPassword());
        user.setPassword(encodedPassword);
        sysUserMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordRequest req) {
        // Get current user ID
        Long userId = UserContextHolder.getUserId();

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // Check old password
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        }

        // Validate new password matches confirm password
        if (!req.getNewPassword().equals(req.getConfirmPassword())) {
            throw new BusinessException(ResultCode.VALIDATION_FAILED, "Passwords do not match");
        }

        // Encode and save new password
        String encodedPassword = passwordEncoder.encode(req.getNewPassword());
        user.setPassword(encodedPassword);
        sysUserMapper.updateById(user);
    }
}

package com.campus.recruitment.modules.auth.service;

import com.campus.recruitment.modules.auth.dto.*;

public interface AuthService {
    LoginResponse register(RegisterRequest req);

    LoginResponse registerStudent(RegisterStudentRequest req);

    LoginResponse registerEnterprise(RegisterEnterpriseRequest req);

    LoginResponse login(LoginRequest req);

    TokenResponse refresh(RefreshTokenRequest req);

    TokenResponse refreshToken(String refreshToken);

    void logout();

    void sendCaptcha(CaptchaRequest req);

    void sendVerificationCode(String target, String type);

    void forgotPassword(ForgotPasswordRequest req);

    void changePassword(ChangePasswordRequest req);
}

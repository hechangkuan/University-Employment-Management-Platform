package com.campus.recruitment.common.enums;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "success"),
    BAD_REQUEST(400, "bad request"),
    UNAUTHORIZED(401, "unauthorized"),
    FORBIDDEN(403, "forbidden"),
    NOT_FOUND(404, "not found"),
    CONFLICT(409, "conflict"),
    VALIDATION_FAILED(422, "validation failed"),
    TOO_MANY_REQUESTS(429, "too many requests"),
    INTERNAL_ERROR(500, "internal error"),

    // Auth errors
    USER_NOT_FOUND(1001, "user not found"),
    INVALID_CREDENTIALS(1002, "invalid credentials"),
    ACCOUNT_DISABLED(1003, "account disabled"),
    ACCOUNT_LOCKED(1004, "account locked"),
    DUPLICATE_USERNAME(1005, "username already exists"),
    USERNAME_ALREADY_EXISTS(1005, "username already exists"),
    VERIFICATION_CODE_ERROR(1006, "verification code error"),
    OLD_PASSWORD_ERROR(1007, "old password error"),
    PASSWORD_ERROR(1007, "password error"),
    TOKEN_EXPIRED(1008, "token expired"),
    TOKEN_INVALID(1009, "token invalid"),
    PASSWORD_MISMATCH(1010, "password mismatch"),

    // Position errors
    POSITION_NOT_FOUND(2001, "position not found"),
    POSITION_CLOSED(2002, "position closed"),
    POSITION_UNDER_REVIEW(2003, "position under review"),

    // Application errors
    ALREADY_APPLIED(3001, "already applied"),
    RESUME_INCOMPLETE(3002, "resume incomplete"),
    APPLICATION_NOT_FOUND(3003, "application not found"),
    CANNOT_WITHDRAW(3004, "cannot withdraw, already viewed by enterprise"),

    // Enterprise errors
    ENTERPRISE_NOT_AUDITED(4001, "enterprise not audited"),
    ENTERPRISE_NOT_FOUND(4002, "enterprise not found"),

    // Interview errors
    INTERVIEW_CONFLICT(5001, "interview time conflict"),
    INTERVIEW_NOT_FOUND(5002, "interview not found"),
    INTERVIEW_EXPIRED(5003, "interview expired"),

    // Offer errors
    OFFER_NOT_FOUND(6001, "offer not found"),
    OFFER_EXPIRED(6002, "offer expired"),
    OFFER_ALREADY_PROCESSED(6003, "offer already processed"),

    // Job fair errors
    JOB_FAIR_FULL(7001, "job fair is full"),
    ALREADY_REGISTERED(7002, "already registered"),

    // File errors
    FILE_TOO_LARGE(8001, "file too large"),
    FILE_TYPE_NOT_ALLOWED(8002, "file type not allowed"),
    FILE_EMPTY(8003, "file is empty"),
    FILE_UPLOAD_FAILED(8004, "file upload failed"),

    // Resume errors
    RESUME_NOT_FOUND(6501, "resume not found"),

    // Student errors
    STUDENT_NOT_FOUND(7003, "student not found"),

    // Permission errors
    PERMISSION_DENIED(9001, "permission denied"),
    OPERATION_TOO_FREQUENT(9002, "operation too frequent"),

    // File errors
    FILE_NAME_INVALID(8005, "file name invalid"),

    // Cooperation errors
    COOPERATION_ALREADY_EXISTS(9003, "cooperation already exists"),

    // Assessment errors
    ASSESSMENT_ALREADY_COMPLETED(9004, "assessment already completed"),
    JSON_PROCESSING_ERROR(9005, "json processing error");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

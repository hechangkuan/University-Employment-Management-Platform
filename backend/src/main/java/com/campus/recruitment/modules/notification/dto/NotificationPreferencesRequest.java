package com.campus.recruitment.modules.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "消息通知偏好设置请求")
public class NotificationPreferencesRequest {
    @Schema(description = "接收系统通知")
    private Boolean systemNotification;

    @Schema(description = "接收面试通知")
    private Boolean interviewNotification;

    @Schema(description = "接收Offer通知")
    private Boolean offerNotification;

    @Schema(description = "接收投递反馈通知")
    private Boolean applicationNotification;

    @Schema(description = "接收邮件通知")
    private Boolean emailNotification;

    @Schema(description = "接收短信通知")
    private Boolean smsNotification;
}

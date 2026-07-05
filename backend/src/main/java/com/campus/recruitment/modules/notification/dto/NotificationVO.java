package com.campus.recruitment.modules.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationVO {

    private Long id;

    private String title;

    private String content;

    private String type;

    private Long refId;

    private Boolean isRead;

    private LocalDateTime createTime;
}

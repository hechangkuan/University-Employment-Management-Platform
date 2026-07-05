package com.campus.recruitment.modules.announcement.dto;

import lombok.Data;

@Data
public class CreateAnnouncementRequest {
    private String title;
    private String content;
    private String type;
    private Boolean isTop;
    private String attachmentUrls;
}

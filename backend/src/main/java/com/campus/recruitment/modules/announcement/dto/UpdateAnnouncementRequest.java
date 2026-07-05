package com.campus.recruitment.modules.announcement.dto;

import lombok.Data;

@Data
public class UpdateAnnouncementRequest {
    private String title;
    private String content;
    private String type;
    private Boolean isTop;
    private String attachmentUrls;
}

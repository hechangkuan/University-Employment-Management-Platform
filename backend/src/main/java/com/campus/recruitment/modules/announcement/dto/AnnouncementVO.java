package com.campus.recruitment.modules.announcement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementVO {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Boolean isTop;
    private Integer status;
    private String attachmentUrls;
    private LocalDateTime createTime;
}

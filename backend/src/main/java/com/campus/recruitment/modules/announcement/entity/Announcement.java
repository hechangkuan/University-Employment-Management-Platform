package com.campus.recruitment.modules.announcement.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_announcement")
public class Announcement extends BaseEntity {

    @TableField("title")
    private String title;

    @TableField("content")
    private String content;

    @TableField("type")
    private String type;

    @TableField("is_top")
    private Boolean isTop;

    /**
     * 状态：0-草稿，1-已发布，2-已下线
     */
    @TableField("status")
    private Integer status;

    @TableField("attachment_urls")
    private String attachmentUrls;
}

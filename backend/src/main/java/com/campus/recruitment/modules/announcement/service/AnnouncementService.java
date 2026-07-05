package com.campus.recruitment.modules.announcement.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.announcement.dto.AnnouncementVO;
import com.campus.recruitment.modules.announcement.dto.CreateAnnouncementRequest;
import com.campus.recruitment.modules.announcement.dto.UpdateAnnouncementRequest;
import com.campus.recruitment.modules.announcement.entity.Announcement;

public interface AnnouncementService {

    PageResult<AnnouncementVO> listAnnouncements(Page<Announcement> page);

    AnnouncementVO getAnnouncementDetail(Long id);

    Announcement createAnnouncement(CreateAnnouncementRequest request);

    AnnouncementVO updateAnnouncement(Long id, UpdateAnnouncementRequest request);

    void toggleTop(Long id);

    void offline(Long id);
}

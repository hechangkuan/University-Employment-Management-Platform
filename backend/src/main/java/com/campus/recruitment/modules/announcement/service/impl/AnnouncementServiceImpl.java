package com.campus.recruitment.modules.announcement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.announcement.dto.AnnouncementVO;
import com.campus.recruitment.modules.announcement.dto.CreateAnnouncementRequest;
import com.campus.recruitment.modules.announcement.dto.UpdateAnnouncementRequest;
import com.campus.recruitment.modules.announcement.entity.Announcement;
import com.campus.recruitment.modules.announcement.mapper.AnnouncementMapper;
import com.campus.recruitment.modules.announcement.service.AnnouncementService;
import com.campus.recruitment.security.auth.UserContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    @Override
    public PageResult<AnnouncementVO> listAnnouncements(Page<Announcement> page) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
                .orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getCreateTime);
        Page<Announcement> result = announcementMapper.selectPage(page, wrapper);
        List<AnnouncementVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return PageResult.of(voList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public AnnouncementVO getAnnouncementDetail(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return convertToVO(announcement);
    }

    @Override
    public Announcement createAnnouncement(CreateAnnouncementRequest req) {
        Integer roleType = UserContextHolder.getRoleType();
        if (roleType == null || (roleType != 3 && roleType != 9)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        Announcement announcement = new Announcement();
        announcement.setTitle(req.getTitle());
        announcement.setContent(req.getContent());
        announcement.setType(req.getType());
        announcement.setIsTop(req.getIsTop() != null ? req.getIsTop() : false);
        announcement.setAttachmentUrls(req.getAttachmentUrls());
        announcement.setStatus(0);
        announcementMapper.insert(announcement);
        return announcement;
    }

    @Override
    public AnnouncementVO updateAnnouncement(Long id, UpdateAnnouncementRequest req) {
        Integer roleType = UserContextHolder.getRoleType();
        if (roleType == null || (roleType != 3 && roleType != 9)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (req.getTitle() != null) {
            announcement.setTitle(req.getTitle());
        }
        if (req.getContent() != null) {
            announcement.setContent(req.getContent());
        }
        if (req.getType() != null) {
            announcement.setType(req.getType());
        }
        if (req.getIsTop() != null) {
            announcement.setIsTop(req.getIsTop());
        }
        if (req.getAttachmentUrls() != null) {
            announcement.setAttachmentUrls(req.getAttachmentUrls());
        }
        announcementMapper.updateById(announcement);
        return convertToVO(announcement);
    }

    @Override
    public void toggleTop(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        announcement.setIsTop(!announcement.getIsTop());
        announcementMapper.updateById(announcement);
    }

    @Override
    public void offline(Long id) {
        Integer roleType = UserContextHolder.getRoleType();
        if (roleType == null || (roleType != 3 && roleType != 9)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        announcement.setStatus(2);
        announcementMapper.updateById(announcement);
    }

    private AnnouncementVO convertToVO(Announcement announcement) {
        return AnnouncementVO.builder()
                .id(announcement.getId())
                .title(announcement.getTitle())
                .content(announcement.getContent())
                .type(announcement.getType())
                .isTop(announcement.getIsTop())
                .status(announcement.getStatus())
                .attachmentUrls(announcement.getAttachmentUrls())
                .createTime(announcement.getCreateTime())
                .build();
    }
}

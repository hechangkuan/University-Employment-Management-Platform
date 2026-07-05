package com.campus.recruitment.modules.position.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.enterprise.entity.Enterprise;
import com.campus.recruitment.modules.enterprise.mapper.EnterpriseMapper;
import com.campus.recruitment.modules.jobfair.entity.JobFair;
import com.campus.recruitment.modules.jobfair.mapper.JobFairMapper;
import com.campus.recruitment.modules.position.entity.Position;
import com.campus.recruitment.modules.position.mapper.PositionMapper;
import com.campus.recruitment.modules.position.mapper.PositionSkillMapper;
import com.campus.recruitment.modules.position.service.PositionService;
import com.campus.recruitment.modules.announcement.entity.Announcement;
import com.campus.recruitment.modules.announcement.mapper.AnnouncementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class PositionServiceImpl implements PositionService {

    private final PositionMapper positionMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final PositionSkillMapper positionSkillMapper;
    private final JobFairMapper jobFairMapper;
    private final AnnouncementMapper announcementMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<Position> searchPositions(String keyword, String category, Integer type,
                                           String city, Integer salaryMin, Integer salaryMax,
                                           String degree, Page<Position> page) {
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getStatus, 1);

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Position::getTitle, keyword);
        }
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Position::getCategory, category);
        }
        if (type != null) {
            wrapper.eq(Position::getType, type);
        }
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Position::getCity, city);
        }
        if (salaryMin != null) {
            wrapper.ge(Position::getSalaryMax, salaryMin);
        }
        if (salaryMax != null) {
            wrapper.le(Position::getSalaryMin, salaryMax);
        }
        if (degree != null && !degree.isEmpty()) {
            wrapper.le(Position::getDegreeRequired, degree);
        }

        wrapper.orderByDesc(Position::getPublishTime);
        return positionMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<?> searchPositions(int page, int size, Map<String, String> allParams) {
        String keyword = allParams.get("keyword");
        String category = allParams.get("category");
        Integer type = allParams.get("type") != null ? Integer.valueOf(allParams.get("type")) : null;
        String city = allParams.get("city");
        Integer salaryMin = allParams.get("salaryMin") != null ? Integer.valueOf(allParams.get("salaryMin")) : null;
        Integer salaryMax = allParams.get("salaryMax") != null ? Integer.valueOf(allParams.get("salaryMax")) : null;
        String degree = allParams.get("degree");
        Page<Position> pageParam = new Page<>(page, size);
        Page<Position> result = searchPositions(keyword, category, type, city, salaryMin, salaryMax, degree, pageParam);
        return PageResult.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public Position getPositionDetail(Long positionId) {
        Position position = positionMapper.selectById(positionId);
        if (position == null) {
            throw new BusinessException(ResultCode.POSITION_NOT_FOUND);
        }
        return position;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Position> getRecommendedPositions(int size) {
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getStatus, 1)
                .orderByDesc(Position::getViewCount)
                .last("LIMIT " + size);
        return positionMapper.selectList(wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getRecommendedPositions() {
        return getRecommendedPositions(10);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getSmartRecommendations() {
        return getRecommendedPositions(6);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getPositionCategories() {
        // Position categories table not yet created; return empty list
        return Collections.emptyList();
    }

    @Override
    @Transactional(readOnly = true)
    public Object getEnterprisePublicInfo(Long enterpriseId) {
        Enterprise enterprise = enterpriseMapper.selectById(enterpriseId);
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }
        return enterprise;
    }

    @Override
    @Transactional(readOnly = true)
    public Object getJobFairs() {
        LambdaQueryWrapper<JobFair> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobFair::getStatus, 1)
               .orderByDesc(JobFair::getStartTime);
        return jobFairMapper.selectList(wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getJobFairDetail(Long fairId) {
        return jobFairMapper.selectById(fairId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<?> getAnnouncements(int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Announcement> pageParam =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
               .orderByDesc(Announcement::getCreateTime);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Announcement> result =
                announcementMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getAnnouncementDetail(Long id) {
        return announcementMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPosition(Long enterpriseId, Position pos) {
        Enterprise enterprise = enterpriseMapper.selectById(enterpriseId);
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        pos.setEnterpriseId(enterpriseId);
        pos.setStatus(0);
        pos.setViewCount(0);
        pos.setApplyCount(0);
        pos.setPublishTime(LocalDateTime.now());
        positionMapper.insert(pos);
        return pos.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePosition(Long positionId, Position pos) {
        Position existing = positionMapper.selectById(positionId);
        if (existing == null) {
            throw new BusinessException(ResultCode.POSITION_NOT_FOUND);
        }
        pos.setId(positionId);
        positionMapper.updateById(pos);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offlinePosition(Long positionId) {
        Position position = positionMapper.selectById(positionId);
        if (position == null) {
            throw new BusinessException(ResultCode.POSITION_NOT_FOUND);
        }
        position.setStatus(2);
        positionMapper.updateById(position);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void republishPosition(Long positionId) {
        Position position = positionMapper.selectById(positionId);
        if (position == null) {
            throw new BusinessException(ResultCode.POSITION_NOT_FOUND);
        }
        position.setStatus(0);
        positionMapper.updateById(position);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Position> listEnterprisePositions(Long enterpriseId, Integer status, Page<Position> page) {
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Position::getEnterpriseId, enterpriseId);
        if (status != null) {
            wrapper.eq(Position::getStatus, status);
        }
        wrapper.orderByDesc(Position::getCreateTime);
        return positionMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long positionId) {
        Position position = positionMapper.selectById(positionId);
        if (position != null) {
            position.setViewCount(position.getViewCount() + 1);
            positionMapper.updateById(position);
        }
    }
}

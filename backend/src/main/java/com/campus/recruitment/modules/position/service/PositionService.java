package com.campus.recruitment.modules.position.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.position.entity.Position;

import java.util.List;
import java.util.Map;

public interface PositionService {

    Page<Position> searchPositions(String keyword, String category, Integer type,
                                    String city, Integer salaryMin, Integer salaryMax,
                                    String degree, Page<Position> page);

    PageResult<?> searchPositions(int page, int size, Map<String, String> allParams);

    Position getPositionDetail(Long positionId);

    List<Position> getRecommendedPositions(int size);

    Object getRecommendedPositions();

    Object getSmartRecommendations();

    Object getPositionCategories();

    Object getEnterprisePublicInfo(Long enterpriseId);

    Object getJobFairs();

    Object getJobFairDetail(Long fairId);

    PageResult<?> getAnnouncements(int page, int size);

    Object getAnnouncementDetail(Long id);

    Long createPosition(Long enterpriseId, Position pos);

    void updatePosition(Long positionId, Position pos);

    void offlinePosition(Long positionId);

    void republishPosition(Long positionId);

    Page<Position> listEnterprisePositions(Long enterpriseId, Integer status, Page<Position> page);

    void incrementViewCount(Long positionId);
}

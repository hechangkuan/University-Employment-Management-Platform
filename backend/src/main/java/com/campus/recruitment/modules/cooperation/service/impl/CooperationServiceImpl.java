package com.campus.recruitment.modules.cooperation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.cooperation.dto.CooperationVO;
import com.campus.recruitment.modules.cooperation.dto.CreateCooperationRequest;
import com.campus.recruitment.modules.cooperation.entity.Cooperation;
import com.campus.recruitment.modules.cooperation.mapper.CooperationMapper;
import com.campus.recruitment.modules.cooperation.service.CooperationService;
import com.campus.recruitment.modules.enterprise.entity.Enterprise;
import com.campus.recruitment.modules.enterprise.mapper.EnterpriseMapper;
import com.campus.recruitment.modules.student.entity.College;
import com.campus.recruitment.modules.student.mapper.CollegeMapper;
import com.campus.recruitment.security.auth.UserContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CooperationServiceImpl implements CooperationService {

    private final CooperationMapper cooperationMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final CollegeMapper collegeMapper;

    @Override
    public PageResult<CooperationVO> listEnterpriseCooperations(Page<Cooperation> page) {
        Long userId = UserContextHolder.getUserId();
        LambdaQueryWrapper<Enterprise> enterpriseWrapper = new LambdaQueryWrapper<>();
        enterpriseWrapper.eq(Enterprise::getUserId, userId);
        Enterprise enterprise = enterpriseMapper.selectOne(enterpriseWrapper);
        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }

        LambdaQueryWrapper<Cooperation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cooperation::getEnterpriseId, enterprise.getId())
                .orderByDesc(Cooperation::getCreateTime);
        Page<Cooperation> result = cooperationMapper.selectPage(page, wrapper);

        List<CooperationVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public Cooperation applyCooperation(CreateCooperationRequest req) {
        Integer roleType = UserContextHolder.getRoleType();
        if (roleType == null || roleType != 2) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        Long userId = UserContextHolder.getUserId();
        LambdaQueryWrapper<Enterprise> enterpriseWrapper = new LambdaQueryWrapper<>();
        enterpriseWrapper.eq(Enterprise::getUserId, userId);
        Enterprise enterprise = enterpriseMapper.selectOne(enterpriseWrapper);

        if (enterprise == null) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_FOUND);
        }
        if (enterprise.getAuditStatus() == null || enterprise.getAuditStatus() != 1) {
            throw new BusinessException(ResultCode.ENTERPRISE_NOT_AUDITED);
        }

        LambdaQueryWrapper<Cooperation> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Cooperation::getEnterpriseId, enterprise.getId())
                .eq(Cooperation::getCollegeId, req.getCollegeId());
        Long count = cooperationMapper.selectCount(existWrapper);
        if (count > 0) {
            throw new BusinessException(ResultCode.COOPERATION_ALREADY_EXISTS);
        }

        Cooperation cooperation = new Cooperation();
        cooperation.setEnterpriseId(enterprise.getId());
        cooperation.setCollegeId(req.getCollegeId());
        cooperation.setCoopType(req.getCoopType());
        cooperation.setDescription(req.getDescription());
        cooperation.setContactName(req.getContactName());
        cooperation.setStatus(0);

        cooperationMapper.insert(cooperation);
        return cooperation;
    }

    @Override
    public void auditCooperation(Long coopId, Integer auditStatus, String remark) {
        Integer roleType = UserContextHolder.getRoleType();
        if (roleType == null || (roleType != 3 && roleType != 9)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        Cooperation cooperation = cooperationMapper.selectById(coopId);
        if (cooperation == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        cooperation.setStatus(auditStatus);
        cooperation.setRemark(remark);
        cooperationMapper.updateById(cooperation);
    }

    @Override
    public PageResult<CooperationVO> listAdminCooperations(Integer status, Page<Cooperation> page) {
        Integer roleType = UserContextHolder.getRoleType();
        if (roleType == null || (roleType != 3 && roleType != 9)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        LambdaQueryWrapper<Cooperation> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Cooperation::getStatus, status);
        }
        wrapper.orderByDesc(Cooperation::getCreateTime);
        Page<Cooperation> result = cooperationMapper.selectPage(page, wrapper);

        List<CooperationVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    private CooperationVO convertToVO(Cooperation cooperation) {
        CooperationVO.CooperationVOBuilder builder = CooperationVO.builder()
                .id(cooperation.getId())
                .coopType(cooperation.getCoopType())
                .description(cooperation.getDescription())
                .status(cooperation.getStatus())
                .createTime(cooperation.getCreateTime());

        if (cooperation.getEnterpriseId() != null) {
            Enterprise enterprise = enterpriseMapper.selectById(cooperation.getEnterpriseId());
            if (enterprise != null) {
                builder.enterpriseName(enterprise.getCompanyName());
            }
        }

        if (cooperation.getCollegeId() != null) {
            College college = collegeMapper.selectById(cooperation.getCollegeId());
            if (college != null) {
                builder.collegeName(college.getName());
            }
        }

        return builder.build();
    }
}

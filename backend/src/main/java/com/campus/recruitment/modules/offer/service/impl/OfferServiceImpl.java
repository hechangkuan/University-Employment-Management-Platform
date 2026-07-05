package com.campus.recruitment.modules.offer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.application.entity.Application;
import com.campus.recruitment.modules.application.mapper.ApplicationMapper;
import com.campus.recruitment.modules.offer.entity.Offer;
import com.campus.recruitment.modules.offer.mapper.OfferMapper;
import com.campus.recruitment.modules.offer.service.OfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
@Service
public class OfferServiceImpl implements OfferService {

    private final OfferMapper offerMapper;
    private final ApplicationMapper applicationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendOffer(Long enterpriseId, Long applicationId, BigDecimal salary,
                           LocalDate entryDate, String entryLocation,
                           Integer contractYears, Integer probationMonths, String description) {
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(ResultCode.APPLICATION_NOT_FOUND);
        }

        String offerCode = "OFF" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        Offer offer = new Offer();
        offer.setApplicationId(applicationId);
        offer.setStudentId(application.getStudentId());
        offer.setEnterpriseId(enterpriseId);
        offer.setPositionId(application.getPositionId());
        offer.setOfferCode(offerCode);
        offer.setSalary(salary != null ? salary.toString() : null);
        offer.setEntryDate(entryDate);
        offer.setEntryLocation(entryLocation);
        offer.setContractYears(contractYears);
        offer.setProbationMonths(probationMonths);
        offer.setDescription(description);
        offer.setStatus(0);
        offer.setExpireTime(LocalDateTime.now().plusDays(7));
        offerMapper.insert(offer);

        // Update application status
        application.setStatus(4);
        applicationMapper.updateById(application);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Offer> listStudentOffers(Long studentId, Integer status, Page<Offer> page) {
        LambdaQueryWrapper<Offer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Offer::getStudentId, studentId);
        if (status != null) {
            wrapper.eq(Offer::getStatus, status);
        }
        wrapper.orderByDesc(Offer::getCreateTime);
        return offerMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Offer> listEnterpriseOffers(Long enterpriseId, Integer status, Page<Offer> page) {
        LambdaQueryWrapper<Offer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Offer::getEnterpriseId, enterpriseId);
        if (status != null) {
            wrapper.eq(Offer::getStatus, status);
        }
        wrapper.orderByDesc(Offer::getCreateTime);
        return offerMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOffer(Long offerId, Long studentId) {
        Offer offer = offerMapper.selectById(offerId);
        if (offer == null) {
            throw new BusinessException(ResultCode.OFFER_NOT_FOUND);
        }
        if (!offer.getStudentId().equals(studentId)) {
            throw new BusinessException(ResultCode.PERMISSION_DENIED);
        }
        if (offer.getStatus() != 0) {
            throw new BusinessException(ResultCode.OFFER_ALREADY_PROCESSED);
        }
        if (offer.getExpireTime() != null && offer.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.OFFER_EXPIRED);
        }

        offer.setStatus(1);
        offerMapper.updateById(offer);

        // Update application status
        Application application = applicationMapper.selectById(offer.getApplicationId());
        if (application != null) {
            application.setStatus(5);
            applicationMapper.updateById(application);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectOffer(Long offerId, Long studentId, String reason) {
        Offer offer = offerMapper.selectById(offerId);
        if (offer == null) {
            throw new BusinessException(ResultCode.OFFER_NOT_FOUND);
        }
        if (!offer.getStudentId().equals(studentId)) {
            throw new BusinessException(ResultCode.PERMISSION_DENIED);
        }
        if (offer.getStatus() != 0) {
            throw new BusinessException(ResultCode.OFFER_ALREADY_PROCESSED);
        }

        offer.setStatus(2);
        offer.setRejectReason(reason);
        offerMapper.updateById(offer);

        // Update application status
        Application application = applicationMapper.selectById(offer.getApplicationId());
        if (application != null) {
            application.setStatus(6);
            applicationMapper.updateById(application);
        }
    }
}

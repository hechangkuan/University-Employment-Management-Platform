package com.campus.recruitment.modules.offer.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.modules.offer.entity.Offer;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface OfferService {

    void sendOffer(Long enterpriseId, Long applicationId, BigDecimal salary,
                   LocalDate entryDate, String entryLocation,
                   Integer contractYears, Integer probationMonths, String description);

    Page<Offer> listStudentOffers(Long studentId, Integer status, Page<Offer> page);

    Page<Offer> listEnterpriseOffers(Long enterpriseId, Integer status, Page<Offer> page);

    void acceptOffer(Long offerId, Long studentId);

    void rejectOffer(Long offerId, Long studentId, String reason);
}

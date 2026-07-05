package com.campus.recruitment.modules.offer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferVO {

    private Long id;

    private String offerCode;

    private String companyName;

    private String positionTitle;

    private String salary;

    private LocalDate entryDate;

    private String entryLocation;

    private Integer status;

    private LocalDateTime expireTime;

    private LocalDateTime createTime;
}

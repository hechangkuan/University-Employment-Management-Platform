package com.campus.recruitment.modules.offer.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateOfferRequest {

    private Long applicationId;

    private String salary;

    private LocalDate entryDate;

    private String entryLocation;

    private Integer contractYears;

    private Integer probationMonths;

    private String description;
}

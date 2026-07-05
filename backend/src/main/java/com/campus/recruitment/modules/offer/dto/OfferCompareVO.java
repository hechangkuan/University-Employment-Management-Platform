package com.campus.recruitment.modules.offer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferCompareVO {

    private Map<String, Object> comparison;

    private String recommendation;
}

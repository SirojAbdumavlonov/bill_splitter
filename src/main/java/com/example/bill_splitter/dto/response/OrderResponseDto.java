package com.example.bill_splitter.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record OrderResponseDto(
    BigDecimal totalBillAmount, // Total amount before applying service fee
    BigDecimal totalServiceFeeAmount, // Sum of service fee
    BigDecimal serviceFeePercent,
    BigDecimal totalAmount,
    List<PersonShareDto> shares,
    int participantsCount
) {}
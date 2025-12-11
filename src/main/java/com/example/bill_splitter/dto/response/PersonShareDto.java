package com.example.bill_splitter.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record PersonShareDto(
    String personName,
    BigDecimal subTotal,  // Sum of all before service fee
    BigDecimal serviceFeeAmount, // Sum of applied service fee
    BigDecimal totalAmount,
    List<ItemShareDto> items
) {
    public record ItemShareDto(
        String itemName,
        BigDecimal fullPrice,
        BigDecimal yourShare,  // Sum paid by me
        int sharedWith   // Number of people sharing
    ){}
}
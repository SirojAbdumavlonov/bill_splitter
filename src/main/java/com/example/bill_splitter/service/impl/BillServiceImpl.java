package com.example.bill_splitter.service.impl;

import com.example.bill_splitter.dto.request.OrderItemDto;
import com.example.bill_splitter.dto.request.OrderRequestDto;
import com.example.bill_splitter.dto.response.OrderResponseDto;
import com.example.bill_splitter.dto.response.PersonShareDto;
import com.example.bill_splitter.service.BillService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BillServiceImpl implements BillService {

    @Override
    public OrderResponseDto split(OrderRequestDto request) {

        List<OrderItemDto> items = request.items();
        BigDecimal serviceFeePercent = request.serviceFeePercent();

        Set<String> uniqueParticipants = extractUniqueParticipants(request);

        BigDecimal totalBillAmount = items.stream()
            .map(OrderItemDto::price)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalServiceFee = totalBillAmount.multiply(serviceFeePercent)
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal totalAmount = totalBillAmount.add(totalServiceFee);

        List<PersonShareDto> shares = calculateIndividualShares(
            items, uniqueParticipants, serviceFeePercent);

        return OrderResponseDto.builder()
            .totalBillAmount(totalBillAmount)
            .totalServiceFeeAmount(totalServiceFee)
            .serviceFeePercent(serviceFeePercent)
            .totalAmount(totalAmount)
            .shares(shares)
            .participantsCount(uniqueParticipants.size())
            .build();
    }

    private Set<String> extractUniqueParticipants(OrderRequestDto request) {
        return request.items().stream()
            .flatMap(item -> item.sharedBy().stream())
            .collect(Collectors.toSet());
    }

    private List<PersonShareDto> calculateIndividualShares(
        List<OrderItemDto> items,
        Set<String> uniqueParticipants,
        BigDecimal serviceFeePercent
    ) {
        List<PersonShareDto> shares = new ArrayList<>();

        for (String participant : uniqueParticipants) {
            List<PersonShareDto.ItemShareDto> itemShares = new ArrayList<>();
            BigDecimal subTotal =  BigDecimal.ZERO;

            for (OrderItemDto item : items) {
                if (item.sharedBy() != null && item.sharedBy().contains(participant)) {
                    int sharesCount = item.sharedBy().size();
                    BigDecimal sharedPrice = item.price().divide(
                        BigDecimal.valueOf(sharesCount), 2, RoundingMode.HALF_UP);

                    itemShares.add(new PersonShareDto.ItemShareDto(
                        item.name(), item.price(), sharedPrice, sharesCount
                    ));

                    subTotal = subTotal.add(sharedPrice);
                }
            }

            BigDecimal serviceFeeAmount = subTotal.multiply(serviceFeePercent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            BigDecimal totalAmount = subTotal.add(serviceFeeAmount);

            shares.add(PersonShareDto.builder()
                    .personName(participant)
                    .subTotal(subTotal)
                    .serviceFeeAmount(serviceFeeAmount)
                    .totalAmount(totalAmount)
                    .items(itemShares)
                    .build());
        }
        return shares;
    }
}
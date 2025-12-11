package com.example.bill_splitter.service;

import com.example.bill_splitter.dto.request.OrderItemDto;
import com.example.bill_splitter.dto.request.OrderRequestDto;
import com.example.bill_splitter.dto.response.OrderResponseDto;
import com.example.bill_splitter.dto.response.PersonShareDto;
import com.example.bill_splitter.service.impl.BillServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class BillSplitterServiceTest {

    private BillService billSplitterService;

    @BeforeEach
    void setUp() {
        billSplitterService = new BillServiceImpl();
    }

    @Test
    @DisplayName("Should split bill equally when all items are shared by everyone")
    void shouldSplitEquallyWhenAllShared() {
        // Given: 4 friends sharing a 100 pizza with 10% service fee
        List<OrderItemDto> items = List.of(
            OrderItemDto.builder()
                .name("Pizza")
                .price(new BigDecimal("100.00"))
                .sharedBy(Arrays.asList("Alice", "Bob", "Charlie", "Diana"))
                .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
            .items(items)
            .serviceFeePercent(new BigDecimal("10"))
            .build();

        // When
        OrderResponseDto response = billSplitterService.split(request);

        // Then
        assertEquals(new BigDecimal("100.00"), response.totalBillAmount());
        assertEquals(new BigDecimal("10.00"), response.totalServiceFeeAmount());
        assertEquals(new BigDecimal("110.00"), response.totalAmount());
        assertEquals(4, response.participantsCount());

        // Each person should pay 27.50 (25 + 2.50 service fee)
        BigDecimal totalFromShares = response.shares().stream()
            .map(PersonShareDto::totalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(response.totalAmount(), totalFromShares);
    }

    @Test
    @DisplayName("Should calculate mixed individual and shared items correctly")
    void shouldCalculateMixedItemsCorrectly() {
        // Given: 4 friends at cafe
        // - Shared Osh: 100 (split 4 ways = 25 each)
        // - Alice's Bread: 50
        // - Bob's salad: 30
        // - Charlie's soup: 25
        // - Diana's steak: 80
        // Service fee: 10%

        List<OrderItemDto> items = Arrays.asList(
            OrderItemDto.builder()
                .name("Osh")
                .price(new BigDecimal("100.00"))
                .sharedBy(Arrays.asList("Alice", "Bob", "Charlie", "Diana"))
                .build(),
            OrderItemDto.builder()
                .name("Bread")
                .price(new BigDecimal("50.00"))
                .sharedBy(Collections.singletonList("Alice"))
                .build(),
            OrderItemDto.builder()
                .name("Salad")
                .price(new BigDecimal("30.00"))
                .sharedBy(Collections.singletonList("Bob"))
                .build(),
            OrderItemDto.builder()
                .name("Soup")
                .price(new BigDecimal("25.00"))
                .sharedBy(Collections.singletonList("Charlie"))
                .build(),
            OrderItemDto.builder()
                .name("Steak")
                .price(new BigDecimal("80.00"))
                .sharedBy(Collections.singletonList("Diana"))
                .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
            .items(items)
            .serviceFeePercent(new BigDecimal("10"))
            .build();

        // When
        OrderResponseDto response = billSplitterService.split(request);

        // Then
        assertEquals(new BigDecimal("285.00"), response.totalBillAmount());
        assertEquals(new BigDecimal("28.50"), response.totalServiceFeeAmount());
        assertEquals(new BigDecimal("313.50"), response.totalAmount());

        // Verify individual shares
        PersonShareDto aliceShare = findShare(response.shares(), "Alice");
        PersonShareDto bobShare = findShare(response.shares(), "Bob");
        PersonShareDto charlieShare = findShare(response.shares(), "Charlie");
        PersonShareDto dianaShare = findShare(response.shares(), "Diana");

        // Alice: 25 (osh) + 50 (bread) = 75, +10% = 82.50
        assertEquals(new BigDecimal("75.00"), aliceShare.subTotal());
        assertEquals(new BigDecimal("7.50"), aliceShare.serviceFeeAmount());

        // Bob: 25 (osh) + 30 (salad) = 55, +10% = 60.50
        assertEquals(new BigDecimal("55.00"), bobShare.subTotal());
        assertEquals(new BigDecimal("5.50"), bobShare.serviceFeeAmount());

        // Charlie: 25 (osh) + 25 (soup) = 50, +10% = 55.00
        assertEquals(new BigDecimal("50.00"), charlieShare.subTotal());
        assertEquals(new BigDecimal("5.00"), charlieShare.serviceFeeAmount());

        // Diana: 25 (osh) + 80 (steak) = 105, +10% = 115.50
        assertEquals(new BigDecimal("105.00"), dianaShare.subTotal());
        assertEquals(new BigDecimal("10.50"), dianaShare.serviceFeeAmount());

        // Verify total matches
        BigDecimal totalFromShares = response.shares().stream()
            .map(PersonShareDto::totalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(response.totalAmount(), totalFromShares);
    }

    @Test
    @DisplayName("Should handle zero service fee")
    void shouldHandleZeroServiceFee() {
        List<OrderItemDto> items = List.of(
            OrderItemDto.builder()
                .name("Coffee")
                .price(new BigDecimal("20.00"))
                .sharedBy(Arrays.asList("Alice", "Bob"))
                .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
            .items(items)
            .serviceFeePercent(BigDecimal.ZERO)
            .build();

        OrderResponseDto response = billSplitterService.split(request);

        assertEquals(BigDecimal.ZERO, response.totalServiceFeeAmount());
        assertEquals(response.totalBillAmount(), response.totalAmount());

        PersonShareDto aliceShare = findShare(response.shares(), "Alice");
        assertEquals(new BigDecimal("10.00"), aliceShare.totalAmount());
    }

    @Test
    @DisplayName("Should handle single person")
    void shouldHandleSinglePerson() {
        List<OrderItemDto> items = Arrays.asList(
            OrderItemDto.builder()
                .name("Hot dog")
                .price(new BigDecimal("15.00"))
                .sharedBy(Collections.singletonList("Alice"))
                .build(),
            OrderItemDto.builder()
                .name("Nuggets")
                .price(new BigDecimal("5.00"))
                .sharedBy(Collections.singletonList("Alice"))
                .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
            .items(items)
            .serviceFeePercent(new BigDecimal("15"))
            .build();

        OrderResponseDto response = billSplitterService.split(request);

        assertEquals(1, response.participantsCount());
        assertEquals(new BigDecimal("20.00"), response.totalBillAmount());
        assertEquals(new BigDecimal("3.00"), response.totalServiceFeeAmount());
        assertEquals(new BigDecimal("23.00"), response.totalAmount());

        PersonShareDto aliceShare = response.shares().get(0);
        assertEquals("Alice", aliceShare.personName());
        assertEquals(response.totalAmount(), aliceShare.totalAmount());
    }


    private PersonShareDto findShare(List<PersonShareDto> shares, String personName) {
        return shares.stream()
            .filter(s -> s.personName().equals(personName))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Share not found for: " + personName));
    }
}
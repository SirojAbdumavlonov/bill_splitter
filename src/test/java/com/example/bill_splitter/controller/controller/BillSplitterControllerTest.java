package com.example.bill_splitter.controller.controller;

import com.example.bill_splitter.controller.BillSplitterController;
import com.example.bill_splitter.dto.request.OrderItemDto;
import com.example.bill_splitter.dto.request.OrderRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BillSplitterController.class)
class BillSplitterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/bills/splitting - Should return correct split for cafe scenario")
    void shouldSplitBillForCafeScenario() throws Exception {
        // Given: 4 friends at a cafe with shared and individual orders
        List<OrderItemDto> items = Arrays.asList(
            OrderItemDto.builder()
                        .name("Shared Osh")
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

        // When & Then
        mockMvc.perform(post("/api/bills/splitting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBillAmount").value(285.00))
                .andExpect(jsonPath("$.serviceFeePercent").value(10))
                .andExpect(jsonPath("$.totalServiceFee").value(28.50))
                .andExpect(jsonPath("$.grandTotal").value(313.50))
                .andExpect(jsonPath("$.participantsCount").value(4))
                .andExpect(jsonPath("$.shares", hasSize(4)))
                .andExpect(jsonPath("$.shares[?(@.personName=='Alice')].subtotal").value(75.00))
                .andExpect(jsonPath("$.shares[?(@.personName=='Bob')].subtotal").value(55.00))
                .andExpect(jsonPath("$.shares[?(@.personName=='Charlie')].subtotal").value(50.00))
                .andExpect(jsonPath("$.shares[?(@.personName=='Diana')].subtotal").value(105.00));
    }

    @Test
    @DisplayName("POST /api/bills/splitting - Should return item details in response")
    void shouldReturnItemDetails() throws Exception {
        List<OrderItemDto> items = Arrays.asList(
            OrderItemDto.builder()
                        .name("Hot dog")
                        .price(new BigDecimal("40.00"))
                        .sharedBy(Arrays.asList("Alice", "Bob"))
                        .build(),
            OrderItemDto.builder()
                        .name("Nuggets")
                        .price(new BigDecimal("12.00"))
                        .sharedBy(Collections.singletonList("Alice"))
                        .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
                .items(items)
                .serviceFeePercent(new BigDecimal("10"))
                .build();

        mockMvc.perform(post("/api/bills/splitting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shares[?(@.personName=='Alice')].items", hasSize(2)))
                .andExpect(jsonPath("$.shares[?(@.personName=='Bob')].items", hasSize(1)));
    }

    @Test
    @DisplayName("POST /api/bills/splitting - Should return 400 for empty items")
    void shouldReturn400ForEmptyItems() throws Exception {
        OrderRequestDto request = OrderRequestDto.builder()
                .items(Collections.emptyList())
                .serviceFeePercent(new BigDecimal("10"))
                .build();

        mockMvc.perform(post("/api/bills/splitting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/bills/splitting - Should return 400 for negative service fee")
    void shouldReturn400ForNegativeServiceFee() throws Exception {
        List<OrderItemDto> items = List.of(
            OrderItemDto.builder()
                        .name("Tea")
                        .price(new BigDecimal("5.00"))
                        .sharedBy(Collections.singletonList("Alice"))
                        .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
                .items(items)
                .serviceFeePercent(new BigDecimal("-5"))
                .build();

        mockMvc.perform(post("/api/bills/splitting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    @DisplayName("POST /api/bills/splitting - Should return 400 for service fee over 100%")
    void shouldReturn400ForServiceFeeOver100() throws Exception {
        List<OrderItemDto> items = List.of(
            OrderItemDto.builder()
                        .name("Tea")
                        .price(new BigDecimal("5.00"))
                        .sharedBy(Collections.singletonList("Alice"))
                        .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
                .items(items)
                .serviceFeePercent(new BigDecimal("150"))
                .build();

        mockMvc.perform(post("/api/bills/splitting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/bills/splitting - Should handle zero service fee")
    void shouldHandleZeroServiceFee() throws Exception {
        List<OrderItemDto> items = List.of(
            OrderItemDto.builder()
                        .name("Tea")
                        .price(new BigDecimal("10.00"))
                        .sharedBy(Arrays.asList("Alice", "Bob"))
                        .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
                .items(items)
                .serviceFeePercent(BigDecimal.ZERO)
                .build();

        mockMvc.perform(post("/api/bills/splitting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalServiceFee").value(0))
                .andExpect(jsonPath("$.grandTotal").value(10.00));
    }

    @Test
    @DisplayName("POST /api/bills/splitting - Should return 400 for missing required fields")
    void shouldReturn400ForMissingFields() throws Exception {
        String invalidJson = "{}";

        mockMvc.perform(post("/api/bills/splitting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/bills/splitting - Should handle partial sharing between participants")
    void shouldHandlePartialSharing() throws Exception {
        // Only Alice and Bob share dessert, Charlie and Diana share wine
        List<OrderItemDto> items = Arrays.asList(
            OrderItemDto.builder()
                        .name("Tea")
                        .price(new BigDecimal("30.00"))
                        .sharedBy(Arrays.asList("Alice", "Bob"))
                        .build(),
            OrderItemDto.builder()
                        .name("Cake")
                        .price(new BigDecimal("50.00"))
                        .sharedBy(Arrays.asList("Charlie", "Diana"))
                        .build()
        );

        OrderRequestDto request = OrderRequestDto.builder()
                .items(items)
                .serviceFeePercent(new BigDecimal("10"))
                .build();

        mockMvc.perform(post("/api/bills/splitting")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.participantsCount").value(4))
                .andExpect(jsonPath("$.totalBillAmount").value(80.00))
                .andExpect(jsonPath("$.shares[?(@.personName=='Alice')].subtotal").value(15.00))
                .andExpect(jsonPath("$.shares[?(@.personName=='Charlie')].subtotal").value(25.00));
    }
}

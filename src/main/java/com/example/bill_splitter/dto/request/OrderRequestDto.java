package com.example.bill_splitter.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record OrderRequestDto(
    @NotEmpty(message = "Order items list cannot be empty")
    @Valid List<OrderItemDto> items,
    @NotNull(message = "Service fee percentage is required")
    @DecimalMin(value = "0.0", message = "Service fee percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Service fee cannot be more than 100%")
    BigDecimal serviceFeePercent) {
}
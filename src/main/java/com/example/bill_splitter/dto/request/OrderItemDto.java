package com.example.bill_splitter.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record OrderItemDto(
    @NotBlank(message = "Order item name cannot be blank")
    String name,
    @NotNull(message = "Order item price is required")
    @Positive(message = "Order item price must be positive")
    BigDecimal price,
    @NotEmpty(message = "Order item must have at least one person sharing it")
    List<@NotBlank(message = "Person name cannot be blank") String> sharedBy
) {}
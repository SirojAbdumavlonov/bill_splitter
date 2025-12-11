package com.example.bill_splitter.service;

import com.example.bill_splitter.dto.request.OrderRequestDto;
import com.example.bill_splitter.dto.response.OrderResponseDto;

public interface BillService {
    OrderResponseDto split(OrderRequestDto orderRequestDto);
}
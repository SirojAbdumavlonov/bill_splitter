package com.example.bill_splitter.controller;

import com.example.bill_splitter.dto.request.OrderRequestDto;
import com.example.bill_splitter.dto.response.OrderResponseDto;
import com.example.bill_splitter.service.BillService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BillSplitterController {

    BillService billService;

    @PostMapping("/splitting")
    public ResponseEntity<OrderResponseDto> split(@RequestBody @Valid OrderRequestDto orderRequestDto) {
        return ResponseEntity.ok(billService.split(orderRequestDto));
    }

}

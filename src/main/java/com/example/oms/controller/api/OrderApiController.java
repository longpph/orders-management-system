package com.example.oms.controller.api;

import com.example.oms.dto.OrderDetailDto;
import com.example.oms.dto.OrderListItemDto;
import com.example.oms.dto.OrderUpdateRequest;
import com.example.oms.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderApiController {

    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailDto> getOrderDetail(@PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.getOrderDetail(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderListItemDto> updateOrder(
            @PathVariable("id") Long id,
            @RequestBody OrderUpdateRequest request
    ) {
        return ResponseEntity.ok(orderService.updateOrder(id, request));
    }
}

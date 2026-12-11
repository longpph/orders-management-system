package com.example.oms.service;

import com.example.oms.dto.OrderDetailDto;
import com.example.oms.dto.OrderListItemDto;
import com.example.oms.dto.OrderUpdateRequest;
import org.springframework.data.domain.Page;

public interface OrderService {

    int PAGE_SIZE = 5;

    Page<OrderListItemDto> getAllOrders(int page);

    Page<OrderListItemDto> getOrdersByDateRange(String startDateStr, String endDateStr, int page);

    Page<OrderListItemDto> getTopOrders(Integer topN, int page);

    OrderDetailDto getOrderDetail(Long id);

    OrderListItemDto updateOrder(Long id, OrderUpdateRequest request);
}

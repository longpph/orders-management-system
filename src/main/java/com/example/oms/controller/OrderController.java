package com.example.oms.controller;

import com.example.oms.dto.OrderListItemDto;
import com.example.oms.exception.BusinessValidationException;
import com.example.oms.service.OrderService;
import com.example.oms.service.ProductCatalogService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
public class OrderController {

    private static final List<Integer> TOP_OPTIONS = List.of(3, 5, 10, 15, 20);
    private static final int DEFAULT_TOP_N = 10;

    private final OrderService orderService;
    private final ProductCatalogService productCatalogService;

    public OrderController(OrderService orderService, ProductCatalogService productCatalogService) {
        this.orderService = orderService;
        this.productCatalogService = productCatalogService;
    }

    @GetMapping("/")
    public String redirectHome() {
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String listOrders(
            @RequestParam(name = "mode", defaultValue = "all") String mode,
            @RequestParam(name = "startDate", required = false) String startDate,
            @RequestParam(name = "endDate", required = false) String endDate,
            @RequestParam(name = "topN", required = false) Integer topN,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model
    ) {
        String normalizedMode = normalizeMode(mode);
        Page<OrderListItemDto> ordersPage;
        Map<String, String> dateErrors = Collections.emptyMap();
        String topError = null;
        String activeMode = normalizedMode;

        if ("date".equals(normalizedMode)) {
            try {
                ordersPage = orderService.getOrdersByDateRange(startDate, endDate, page);
            } catch (BusinessValidationException ex) {
                dateErrors = ex.getFieldErrors();
                ordersPage = orderService.getAllOrders(0);
                activeMode = "all";
            }
        } else if ("top".equals(normalizedMode)) {
            try {
                ordersPage = orderService.getTopOrders(topN, page);
            } catch (BusinessValidationException ex) {
                topError = ex.getFieldErrors().getOrDefault("topN", ex.getMessage());
                ordersPage = orderService.getAllOrders(0);
                activeMode = "all";
            }
        } else {
            ordersPage = orderService.getAllOrders(page);
            activeMode = "all";
        }

        model.addAttribute("ordersPage", ordersPage);
        model.addAttribute("activeMode", activeMode);
        model.addAttribute("startDate", startDate == null ? "" : startDate.trim());
        model.addAttribute("endDate", endDate == null ? "" : endDate.trim());
        model.addAttribute("selectedTopN", topN != null ? topN : DEFAULT_TOP_N);
        model.addAttribute("topOptions", TOP_OPTIONS);
        model.addAttribute("dateErrors", dateErrors);
        model.addAttribute("topError", topError);
        model.addAttribute("productTypes", productCatalogService.getAllProductTypes());

        return "orders/list";
    }

    private String normalizeMode(String mode) {
        if ("date".equalsIgnoreCase(mode)) {
            return "date";
        }
        if ("top".equalsIgnoreCase(mode)) {
            return "top";
        }
        return "all";
    }
}

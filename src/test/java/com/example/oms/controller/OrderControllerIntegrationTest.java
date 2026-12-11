package com.example.oms.controller;

import com.example.oms.model.Order;
import com.example.oms.model.Product;
import com.example.oms.model.ProductType;
import com.example.oms.repository.OrderRepository;
import com.example.oms.repository.ProductRepository;
import com.example.oms.repository.ProductTypeRepository;
import com.example.oms.util.DateParseUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductTypeRepository productTypeRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private ProductType phoneType;
    private ProductType laptopType;
    private Product iphone;
    private Product dell;
    private Order order;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        productTypeRepository.deleteAll();

        phoneType = productTypeRepository.save(new ProductType("Điện thoại"));
        laptopType = productTypeRepository.save(new ProductType("Laptop"));

        iphone = productRepository.save(new Product("iPhone X", new BigDecimal("1000.00"), "Đang bán", phoneType));
        dell = productRepository.save(new Product("Dell Vostro 5302", new BigDecimal("400.00"), "Đang bán", laptopType));

        order = orderRepository.save(new Order(LocalDateTime.of(2020, 3, 21, 9, 30), 2, iphone));
    }

    @Test
    void rootUrl_shouldRedirectToOrders() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
    }

    @Test
    void ordersPage_shouldRenderOrdersWithDynamicTotal() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Thống kê đơn hàng")))
                .andExpect(content().string(containsString("iPhone X")))
                .andExpect(content().string(containsString("2,000")));
    }

    @Test
    void ordersPageDateFilter_shouldRenderValidationErrorWhenEndDateNotAfterStartDate() throws Exception {
        mockMvc.perform(get("/orders")
                        .param("mode", "date")
                        .param("startDate", "28/12/2020")
                        .param("endDate", "21/12/2020"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ngày kết thúc phải lớn hơn ngày bắt đầu")));
    }

    @Test
    void productsApi_shouldReturnProductsForSelectedType() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("productTypeId", laptopType.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Dell Vostro 5302"));
    }

    @Test
    void updateOrderApi_shouldUpdateSuccessfullyWithCsrfAndReturnNewTotal() throws Exception {
        String todayStr = DateParseUtils.formatDate(DateParseUtils.todayInVietnam());
        String payload = """
                {
                  "productTypeId": %d,
                  "productId": %d,
                  "purchaseDate": "%s",
                  "quantity": "3"
                }
                """.formatted(laptopType.getId(), dell.getId(), todayStr);

        mockMvc.perform(put("/api/v1/orders/{id}", order.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Dell Vostro 5302"))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.totalAmount").value(1200.0));
    }

    @Test
    void updateOrderApi_shouldReturn400WithFieldErrorsOnInvalidInput() throws Exception {
        String payload = """
                {
                  "productTypeId": %d,
                  "productId": %d,
                  "purchaseDate": "01/01/2020",
                  "quantity": "-5"
                }
                """.formatted(phoneType.getId(), iphone.getId());

        mockMvc.perform(put("/api/v1/orders/{id}", order.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.purchaseDate").exists())
                .andExpect(jsonPath("$.fieldErrors.quantity").exists());
    }
}

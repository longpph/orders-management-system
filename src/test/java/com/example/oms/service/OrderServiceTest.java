package com.example.oms.service;

import com.example.oms.dto.OrderDetailDto;
import com.example.oms.dto.OrderListItemDto;
import com.example.oms.dto.OrderUpdateRequest;
import com.example.oms.exception.BusinessValidationException;
import com.example.oms.exception.ResourceNotFoundException;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductTypeRepository productTypeRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private ProductType phoneType;
    private ProductType laptopType;
    private Product iphone;
    private Product macbook;
    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        productTypeRepository.deleteAll();

        phoneType = productTypeRepository.save(new ProductType("Điện thoại"));
        laptopType = productTypeRepository.save(new ProductType("Laptop"));

        iphone = productRepository.save(new Product("iPhone X", new BigDecimal("1000.00"), "Đang bán", phoneType));
        macbook = productRepository.save(new Product("MacBook Pro", new BigDecimal("2000.00"), "Đang bán", laptopType));

        List<Order> orders = List.of(
                new Order(LocalDateTime.of(2020, 12, 20, 10, 0), 1, iphone),   // 1000
                new Order(LocalDateTime.of(2020, 12, 21, 0, 0), 2, iphone),    // 2000
                new Order(LocalDateTime.of(2020, 12, 24, 15, 30), 3, macbook), // 6000
                new Order(LocalDateTime.of(2020, 12, 28, 23, 59), 1, macbook), // 2000
                new Order(LocalDateTime.of(2020, 12, 29, 8, 0), 5, iphone),    // 5000
                new Order(LocalDateTime.of(2021, 1, 10, 9, 0), 2, macbook),    // 4000
                new Order(LocalDateTime.of(2021, 2, 11, 9, 0), 4, macbook),    // 8000
                new Order(LocalDateTime.of(2021, 3, 12, 9, 0), 1, iphone)      // 1000
        );
        List<Order> saved = orderRepository.saveAll(orders);
        sampleOrder = saved.getFirst();
    }

    @Test
    void getAllOrders_shouldPaginateFivePerPageAndComputeTotalDynamically() {
        Page<OrderListItemDto> page0 = orderService.getAllOrders(0);
        Page<OrderListItemDto> page1 = orderService.getAllOrders(1);

        assertThat(page0.getSize()).isEqualTo(5);
        assertThat(page0.getContent()).hasSize(5);
        assertThat(page0.getTotalElements()).isEqualTo(8);
        assertThat(page0.getTotalPages()).isEqualTo(2);
        assertThat(page0.getContent().getFirst().totalAmount()).isEqualByComparingTo("1000.00");

        assertThat(page1.getContent()).hasSize(3);
    }

    @Test
    void getOrdersByDateRange_shouldIncludeFullEndDate() {
        Page<OrderListItemDto> result = orderService.getOrdersByDateRange("21/12/2020", "28/12/2020", 0);

        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getContent())
                .extracting(OrderListItemDto::totalAmount)
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .containsExactly(
                        new BigDecimal("2000.00"),
                        new BigDecimal("6000.00"),
                        new BigDecimal("2000.00")
                );
    }

    @Test
    void getOrdersByDateRange_shouldRejectInvalidDateOrEndNotAfterStart() {
        assertThatThrownBy(() -> orderService.getOrdersByDateRange("31/02/2020", "28/12/2020", 0))
                .isInstanceOf(BusinessValidationException.class)
                .satisfies(ex -> {
                    BusinessValidationException bve = (BusinessValidationException) ex;
                    assertThat(bve.getFieldErrors()).containsKey("startDate");
                });

        assertThatThrownBy(() -> orderService.getOrdersByDateRange("28/12/2020", "28/12/2020", 0))
                .isInstanceOf(BusinessValidationException.class)
                .satisfies(ex -> {
                    BusinessValidationException bve = (BusinessValidationException) ex;
                    assertThat(bve.getFieldErrors()).containsKey("endDate");
                });
    }

    @Test
    void getTopOrders_shouldSortByDynamicTotalAndCapPaginationAtTopN() {
        Page<OrderListItemDto> page0 = orderService.getTopOrders(7, 0);
        Page<OrderListItemDto> page1 = orderService.getTopOrders(7, 1);

        assertThat(page0.getTotalElements()).isEqualTo(7);
        assertThat(page0.getTotalPages()).isEqualTo(2);
        assertThat(page0.getContent()).hasSize(5);
        assertThat(page1.getContent()).hasSize(2);

        assertThat(page0.getContent().get(0).totalAmount()).isEqualByComparingTo("8000.00");
        assertThat(page0.getContent().get(1).totalAmount()).isEqualByComparingTo("6000.00");
        assertThat(page0.getContent().get(2).totalAmount()).isEqualByComparingTo("5000.00");
        assertThat(page0.getContent().get(3).totalAmount()).isEqualByComparingTo("4000.00");
    }

    @Test
    void updateOrder_shouldPersistChangesWithinOrderDateToTodayRangeAndRecalculateTotal() {
        LocalDate today = DateParseUtils.todayInVietnam();
        String todayStr = DateParseUtils.formatDate(today);

        OrderUpdateRequest request = new OrderUpdateRequest(
                laptopType.getId(),
                macbook.getId(),
                todayStr,
                "3"
        );

        OrderListItemDto updated = orderService.updateOrder(sampleOrder.getId(), request);

        assertThat(updated.productName()).isEqualTo("MacBook Pro");
        assertThat(updated.productTypeName()).isEqualTo("Laptop");
        assertThat(updated.quantity()).isEqualTo(3);
        assertThat(updated.totalAmount()).isEqualByComparingTo("6000.00");

        OrderDetailDto detail = orderService.getOrderDetail(sampleOrder.getId());
        assertThat(detail.purchaseDate()).isEqualTo(todayStr);
        assertThat(detail.productId()).isEqualTo(macbook.getId());
    }

    @Test
    void updateOrder_shouldRejectDateBeforeCurrentOrderDateAndDateAfterToday() {
        LocalDate beforeOrderDate = sampleOrder.getPurchaseDate().toLocalDate().minusDays(1);
        LocalDate tomorrow = DateParseUtils.todayInVietnam().plusDays(1);

        // Ngày mua nhỏ hơn ngày hiện có của đơn hàng, số lượng = 0, sản phẩm không khớp loại
        OrderUpdateRequest beforeOrderRequest = new OrderUpdateRequest(
                phoneType.getId(),
                macbook.getId(),
                DateParseUtils.formatDate(beforeOrderDate),
                "0"
        );

        assertThatThrownBy(() -> orderService.updateOrder(sampleOrder.getId(), beforeOrderRequest))
                .isInstanceOf(BusinessValidationException.class)
                .satisfies(ex -> {
                    BusinessValidationException bve = (BusinessValidationException) ex;
                    assertThat(bve.getFieldErrors())
                            .containsKeys("productId", "purchaseDate", "quantity");
                });

        // Ngày mua lớn hơn ngày hôm nay
        OrderUpdateRequest futureDateRequest = new OrderUpdateRequest(
                phoneType.getId(),
                iphone.getId(),
                DateParseUtils.formatDate(tomorrow),
                "2"
        );

        assertThatThrownBy(() -> orderService.updateOrder(sampleOrder.getId(), futureDateRequest))
                .isInstanceOf(BusinessValidationException.class)
                .satisfies(ex -> {
                    BusinessValidationException bve = (BusinessValidationException) ex;
                    assertThat(bve.getFieldErrors()).containsKey("purchaseDate");
                });
    }

    @Test
    void updateOrder_shouldRejectInvalidDateFormatAndBlankQuantity() {
        OrderUpdateRequest invalidRequest = new OrderUpdateRequest(
                phoneType.getId(),
                iphone.getId(),
                "2028-05-01",
                "   "
        );

        assertThatThrownBy(() -> orderService.updateOrder(sampleOrder.getId(), invalidRequest))
                .isInstanceOf(BusinessValidationException.class)
                .satisfies(ex -> {
                    BusinessValidationException bve = (BusinessValidationException) ex;
                    assertThat(bve.getFieldErrors())
                            .containsKeys("purchaseDate", "quantity");
                });
    }

    @Test
    void getOrderDetail_shouldThrowNotFoundForUnknownId() {
        assertThatThrownBy(() -> orderService.getOrderDetail(999999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

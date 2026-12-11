package com.example.oms.service.impl;

import com.example.oms.dto.OrderDetailDto;
import com.example.oms.dto.OrderListItemDto;
import com.example.oms.dto.OrderUpdateRequest;
import com.example.oms.exception.BusinessValidationException;
import com.example.oms.exception.ResourceNotFoundException;
import com.example.oms.model.Order;
import com.example.oms.model.Product;
import com.example.oms.repository.OrderRepository;
import com.example.oms.repository.ProductRepository;
import com.example.oms.repository.ProductTypeRepository;
import com.example.oms.service.OrderService;
import com.example.oms.util.DateParseUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private static final int MAX_TOP_N = 1000;
    private static final Pattern POSITIVE_INTEGER_PATTERN = Pattern.compile("^[1-9]\\d*$");

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductTypeRepository productTypeRepository;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            ProductTypeRepository productTypeRepository
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.productTypeRepository = productTypeRepository;
    }

    @Override
    public Page<OrderListItemDto> getAllOrders(int page) {
        int safePage = Math.max(0, page);
        Page<OrderListItemDto> result = orderRepository.findAllOrderItems(PageRequest.of(safePage, PAGE_SIZE));
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            return orderRepository.findAllOrderItems(PageRequest.of(result.getTotalPages() - 1, PAGE_SIZE));
        }
        return result;
    }

    @Override
    public Page<OrderListItemDto> getOrdersByDateRange(String startDateStr, String endDateStr, int page) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        Optional<LocalDate> startDateOpt = validateStrictDate(
                startDateStr,
                "startDate",
                "Ngày bắt đầu không được để trống",
                "Ngày bắt đầu phải có định dạng dd/MM/yyyy hợp lệ",
                fieldErrors
        );

        Optional<LocalDate> endDateOpt = validateStrictDate(
                endDateStr,
                "endDate",
                "Ngày kết thúc không được để trống",
                "Ngày kết thúc phải có định dạng dd/MM/yyyy hợp lệ",
                fieldErrors
        );

        if (startDateOpt.isPresent() && endDateOpt.isPresent()) {
            if (!endDateOpt.get().isAfter(startDateOpt.get())) {
                fieldErrors.put("endDate", "Ngày kết thúc phải lớn hơn ngày bắt đầu");
            }
        }

        if (!fieldErrors.isEmpty()) {
            throw new BusinessValidationException("Thông tin lọc theo khoảng thời gian không hợp lệ", fieldErrors);
        }

        LocalDateTime startInclusive = startDateOpt.get().atStartOfDay();
        LocalDateTime endExclusive = endDateOpt.get().plusDays(1).atStartOfDay();

        int safePage = Math.max(0, page);
        Page<OrderListItemDto> result = orderRepository.findOrderItemsByDateRange(
                startInclusive,
                endExclusive,
                PageRequest.of(safePage, PAGE_SIZE)
        );
        if (result.getTotalPages() > 0 && safePage >= result.getTotalPages()) {
            return orderRepository.findOrderItemsByDateRange(
                    startInclusive,
                    endExclusive,
                    PageRequest.of(result.getTotalPages() - 1, PAGE_SIZE)
            );
        }
        return result;
    }

    @Override
    public Page<OrderListItemDto> getTopOrders(Integer topN, int page) {
        if (topN == null || topN < 1 || topN > MAX_TOP_N) {
            Map<String, String> errors = Map.of(
                    "topN",
                    "Số lượng đơn hàng top phải là số nguyên dương từ 1 đến " + MAX_TOP_N
            );
            throw new BusinessValidationException("Số lượng top đơn hàng không hợp lệ", errors);
        }

        List<OrderListItemDto> topOrders = orderRepository.findTopOrderItemsByTotalAmount(PageRequest.of(0, topN));
        int totalElements = topOrders.size();
        if (totalElements == 0) {
            return new PageImpl<>(Collections.emptyList(), PageRequest.of(0, PAGE_SIZE), 0);
        }

        int totalPages = (int) Math.ceil((double) totalElements / PAGE_SIZE);
        int safePage = Math.min(Math.max(0, page), totalPages - 1);
        int fromIndex = safePage * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalElements);

        Pageable pageable = PageRequest.of(safePage, PAGE_SIZE);
        return new PageImpl<>(topOrders.subList(fromIndex, toIndex), pageable, totalElements);
    }

    @Override
    public OrderDetailDto getOrderDetail(Long id) {
        Order order = orderRepository.findByIdWithProductAndType(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng mã số " + id));

        Product product = order.getProduct();
        return new OrderDetailDto(
                order.getId(),
                product.getProductType().getId(),
                product.getId(),
                DateParseUtils.formatDate(order.getPurchaseDate()),
                order.getQuantity()
        );
    }

    @Override
    @Transactional
    public OrderListItemDto updateOrder(Long id, OrderUpdateRequest request) {
        Order order = orderRepository.findByIdWithProductAndType(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng mã số " + id));

        if (request == null) {
            throw new BusinessValidationException(
                    "Dữ liệu chỉnh sửa đơn hàng không được để trống",
                    Map.of("request", "Dữ liệu gửi lên không hợp lệ")
            );
        }

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        if (request.productTypeId() == null) {
            fieldErrors.put("productTypeId", "Loại sản phẩm không được để trống");
        } else if (!productTypeRepository.existsById(request.productTypeId())) {
            fieldErrors.put("productTypeId", "Loại sản phẩm không tồn tại");
        }

        Product selectedProduct = null;
        if (request.productId() == null) {
            fieldErrors.put("productId", "Sản phẩm không được để trống");
        } else {
            selectedProduct = productRepository.findByIdWithProductType(request.productId()).orElse(null);
            if (selectedProduct == null) {
                fieldErrors.put("productId", "Sản phẩm không tồn tại");
            } else if (request.productTypeId() != null
                    && !selectedProduct.getProductType().getId().equals(request.productTypeId())) {
                fieldErrors.put("productId", "Sản phẩm không thuộc loại sản phẩm đã chọn");
            }
        }

        Optional<LocalDate> purchaseDateOpt = validateStrictDate(
                request.purchaseDate(),
                "purchaseDate",
                "Ngày mua không được để trống",
                "Ngày mua phải có định dạng dd/MM/yyyy hợp lệ",
                fieldErrors
        );

        if (purchaseDateOpt.isPresent()) {
            LocalDate newPurchaseDate = purchaseDateOpt.get();
            LocalDate currentOrderDate = order.getPurchaseDate().toLocalDate();
            LocalDate today = DateParseUtils.todayInVietnam();

            if (newPurchaseDate.isBefore(currentOrderDate)) {
                fieldErrors.put(
                        "purchaseDate",
                        "Ngày mua phải từ ngày hiện tại của đơn hàng ("
                                + DateParseUtils.formatDate(currentOrderDate) + ") trở đi"
                );
            } else if (newPurchaseDate.isAfter(today)) {
                fieldErrors.put(
                        "purchaseDate",
                        "Ngày mua không được lớn hơn ngày hôm nay ("
                                + DateParseUtils.formatDate(today) + ")"
                );
            }
        }

        Integer parsedQuantity = validatePositiveInteger(request.quantity(), fieldErrors);

        if (!fieldErrors.isEmpty()) {
            throw new BusinessValidationException("Dữ liệu chỉnh sửa đơn hàng không hợp lệ", fieldErrors);
        }

        order.setProduct(selectedProduct);
        order.setPurchaseDate(purchaseDateOpt.get().atStartOfDay());
        order.setQuantity(parsedQuantity);

        Order savedOrder = orderRepository.save(order);
        return new OrderListItemDto(
                savedOrder.getId(),
                selectedProduct.getName(),
                selectedProduct.getPrice(),
                selectedProduct.getProductType().getName(),
                savedOrder.getPurchaseDate(),
                savedOrder.getQuantity()
        );
    }

    private Optional<LocalDate> validateStrictDate(
            String rawValue,
            String fieldName,
            String blankMessage,
            String invalidFormatMessage,
            Map<String, String> fieldErrors
    ) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            fieldErrors.put(fieldName, blankMessage);
            return Optional.empty();
        }
        Optional<LocalDate> parsed = DateParseUtils.parseStrictDate(rawValue);
        if (parsed.isEmpty()) {
            fieldErrors.put(fieldName, invalidFormatMessage);
        }
        return parsed;
    }

    private Integer validatePositiveInteger(String rawQuantity, Map<String, String> fieldErrors) {
        if (rawQuantity == null || rawQuantity.trim().isEmpty()) {
            fieldErrors.put("quantity", "Số lượng không được để trống");
            return null;
        }
        String trimmed = rawQuantity.trim();
        if (!POSITIVE_INTEGER_PATTERN.matcher(trimmed).matches()) {
            fieldErrors.put("quantity", "Số lượng phải là số nguyên dương");
            return null;
        }
        try {
            return Integer.valueOf(trimmed);
        } catch (NumberFormatException ex) {
            fieldErrors.put("quantity", "Số lượng vượt quá giới hạn cho phép");
            return null;
        }
    }
}

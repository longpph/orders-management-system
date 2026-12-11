package com.example.oms.config;

import com.example.oms.model.Order;
import com.example.oms.model.Product;
import com.example.oms.model.ProductType;
import com.example.oms.repository.OrderRepository;
import com.example.oms.repository.ProductRepository;
import com.example.oms.repository.ProductTypeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final ProductTypeRepository productTypeRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public DataSeeder(
            ProductTypeRepository productTypeRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository
    ) {
        this.productTypeRepository = productTypeRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (productTypeRepository.count() > 0) {
            return;
        }

        ProductType phone = productTypeRepository.save(new ProductType("Điện thoại"));
        ProductType laptop = productTypeRepository.save(new ProductType("Laptop"));
        ProductType tablet = productTypeRepository.save(new ProductType("Máy tính bảng"));
        ProductType accessory = productTypeRepository.save(new ProductType("Phụ kiện"));

        Product iphoneX = productRepository.save(new Product("iPhone X", new BigDecimal("1000.00"), "Đang bán", phone));
        Product note10 = productRepository.save(new Product("Samsung Note 10", new BigDecimal("1200.00"), "Đang bán", phone));
        Product iphone8Plus = productRepository.save(new Product("iPhone 8 Plus 128GB", new BigDecimal("500.00"), "Đang bán", phone));
        Product oppoF10 = productRepository.save(new Product("Oppo F10", new BigDecimal("350.00"), "Đang bán", phone));

        Product dellVostro = productRepository.save(new Product("Dell Vostro 5302", new BigDecimal("400.00"), "Đang bán", laptop));
        Product acer5302 = productRepository.save(new Product("Acer 5302", new BigDecimal("600.00"), "Đang bán", laptop));
        Product macbookPro = productRepository.save(new Product("MacBook Pro 14 M3", new BigDecimal("1800.00"), "Đang bán", laptop));
        Product thinkPad = productRepository.save(new Product("ThinkPad X1 Carbon", new BigDecimal("1500.00"), "Đang bán", laptop));

        Product ipadPro = productRepository.save(new Product("iPad Pro 11 inch", new BigDecimal("950.00"), "Đang bán", tablet));
        Product galaxyTab = productRepository.save(new Product("Samsung Galaxy Tab S9", new BigDecimal("850.00"), "Đang bán", tablet));

        Product airPods = productRepository.save(new Product("AirPods Pro 2", new BigDecimal("250.00"), "Đang bán", accessory));
        Product mxMaster = productRepository.save(new Product("Logitech MX Master 3S", new BigDecimal("120.00"), "Đang bán", accessory));

        List<Order> sampleOrders = List.of(
                new Order(LocalDateTime.of(2026, 11, 2, 9, 30), 1, iphoneX),
                new Order(LocalDateTime.of(2026, 11, 5, 14, 15), 2, note10),
                new Order(LocalDateTime.of(2026, 11, 8, 10, 0), 3, dellVostro),
                new Order(LocalDateTime.of(2026, 11, 11, 16, 45), 1, acer5302),
                new Order(LocalDateTime.of(2026, 11, 14, 11, 20), 2, iphone8Plus),
                new Order(LocalDateTime.of(2026, 11, 17, 8, 10), 3, oppoF10),
                new Order(LocalDateTime.of(2026, 11, 20, 10, 0), 2, macbookPro),
                new Order(LocalDateTime.of(2026, 11, 23, 15, 30), 1, thinkPad),
                new Order(LocalDateTime.of(2026, 11, 26, 19, 0), 3, ipadPro),
                new Order(LocalDateTime.of(2026, 11, 29, 11, 45), 4, airPods),
                new Order(LocalDateTime.of(2026, 12, 1, 13, 0), 2, galaxyTab),
                new Order(LocalDateTime.of(2026, 12, 3, 9, 0), 5, mxMaster),
                new Order(LocalDateTime.of(2026, 12, 6, 17, 20), 3, macbookPro),
                new Order(LocalDateTime.of(2026, 12, 9, 12, 10), 2, thinkPad),
                new Order(LocalDateTime.of(2026, 12, 11, 9, 45), 4, iphoneX)
        );
        orderRepository.saveAll(sampleOrders);
    }
}

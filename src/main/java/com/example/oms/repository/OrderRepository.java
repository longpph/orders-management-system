package com.example.oms.repository;

import com.example.oms.dto.OrderListItemDto;
import com.example.oms.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query(
            value = """
                    SELECT new com.example.oms.dto.OrderListItemDto(
                        o.id, p.name, p.price, pt.name, o.purchaseDate, o.quantity
                    )
                    FROM Order o
                    JOIN o.product p
                    JOIN p.productType pt
                    ORDER BY o.id ASC
                    """,
            countQuery = "SELECT COUNT(o) FROM Order o"
    )
    Page<OrderListItemDto> findAllOrderItems(Pageable pageable);

    @Query(
            value = """
                    SELECT new com.example.oms.dto.OrderListItemDto(
                        o.id, p.name, p.price, pt.name, o.purchaseDate, o.quantity
                    )
                    FROM Order o
                    JOIN o.product p
                    JOIN p.productType pt
                    WHERE o.purchaseDate >= :startInclusive AND o.purchaseDate < :endExclusive
                    ORDER BY o.purchaseDate ASC, o.id ASC
                    """,
            countQuery = """
                    SELECT COUNT(o)
                    FROM Order o
                    WHERE o.purchaseDate >= :startInclusive AND o.purchaseDate < :endExclusive
                    """
    )
    Page<OrderListItemDto> findOrderItemsByDateRange(
            @Param("startInclusive") LocalDateTime startInclusive,
            @Param("endExclusive") LocalDateTime endExclusive,
            Pageable pageable
    );

    @Query("""
            SELECT new com.example.oms.dto.OrderListItemDto(
                o.id, p.name, p.price, pt.name, o.purchaseDate, o.quantity
            )
            FROM Order o
            JOIN o.product p
            JOIN p.productType pt
            ORDER BY (p.price * o.quantity) DESC, o.id DESC
            """)
    List<OrderListItemDto> findTopOrderItemsByTotalAmount(Pageable pageable);

    @Query("""
            SELECT o
            FROM Order o
            JOIN FETCH o.product p
            JOIN FETCH p.productType pt
            WHERE o.id = :id
            """)
    Optional<Order> findByIdWithProductAndType(@Param("id") Long id);
}

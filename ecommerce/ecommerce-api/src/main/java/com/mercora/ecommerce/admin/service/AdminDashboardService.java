package com.mercora.ecommerce.admin.service;

import com.mercora.ecommerce.admin.dto.AdminDashboardResponse;
import com.mercora.ecommerce.admin.dto.LowStockProductDto;
import com.mercora.ecommerce.admin.dto.TopProductDto;
import com.mercora.ecommerce.orders.entity.OrderStatus;
import com.mercora.ecommerce.orders.repository.OrderItemRepository;
import com.mercora.ecommerce.orders.repository.OrderRepository;
import com.mercora.ecommerce.products.entity.Product;
import com.mercora.ecommerce.products.repository.ProductRepository;
import com.mercora.ecommerce.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private static final int LOW_STOCK_THRESHOLD = 5;
    private static final int TOP_PRODUCTS_LIMIT = 5;
    private static final Set<OrderStatus> REVENUE_STATUSES = Set.of(
            OrderStatus.PAID, OrderStatus.PROCESSING, OrderStatus.SHIPPED, OrderStatus.DELIVERED);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        BigDecimal revenue = orderRepository.sumTotalByStatusIn(REVENUE_STATUSES);
        long paidOrders = orderRepository.countByStatusIn(REVENUE_STATUSES);
        BigDecimal averageTicket = paidOrders > 0
                ? revenue.divide(BigDecimal.valueOf(paidOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        Map<String, Long> ordersByStatus = orderRepository.countGroupedByStatus().stream()
                .collect(Collectors.toMap(
                        row -> ((OrderStatus) row[0]).name(),
                        row -> (Long) row[1]));

        List<TopProductDto> topProducts = orderItemRepository
                .findTopSellingProducts(PageRequest.of(0, TOP_PRODUCTS_LIMIT))
                .stream()
                .map(row -> TopProductDto.builder()
                        .productId((java.util.UUID) row[0])
                        .productName((String) row[1])
                        .quantitySold((Long) row[2])
                        .build())
                .toList();

        List<LowStockProductDto> lowStockProducts = productRepository
                .findByActiveTrueAndStockLessThanEqual(LOW_STOCK_THRESHOLD)
                .stream()
                .map(this::toLowStockDto)
                .toList();

        return AdminDashboardResponse.builder()
                .revenue(revenue.setScale(2, RoundingMode.HALF_UP))
                .totalOrders(orderRepository.count())
                .paidOrders(paidOrders)
                .totalCustomers(userRepository.count())
                .averageTicket(averageTicket)
                .topProducts(topProducts)
                .lowStockProducts(lowStockProducts)
                .ordersByStatus(ordersByStatus)
                .build();
    }

    private LowStockProductDto toLowStockDto(Product product) {
        return LowStockProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .stock(product.getStock())
                .price(product.getPrice())
                .build();
    }
}

package com.mercora.ecommerce.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private BigDecimal revenue;
    private long totalOrders;
    private long paidOrders;
    private long totalCustomers;
    private BigDecimal averageTicket;
    private List<TopProductDto> topProducts;
    private List<LowStockProductDto> lowStockProducts;
    private Map<String, Long> ordersByStatus;
}

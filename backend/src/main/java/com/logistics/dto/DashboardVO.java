package com.logistics.dto;

import com.logistics.entity.Order;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {
    private Long totalOrders;
    private Long pendingOrders;
    private Long pickedUpOrders;
    private Long inTransitOrders;
    private Long deliveringOrders;
    private Long deliveredOrders;
    private Long cancelledOrders;
    private Long totalWarehouses;
    private Long activeWarehouses;
    private Long totalVehicles;
    private Long idleVehicles;
    private Long inTransitVehicles;
    private Long maintenanceVehicles;
    private Long totalDrivers;
    private Long availableDrivers;
    private Long busyDrivers;
    private Long restDrivers;
    private List<Map<String, Object>> statusDistribution;
    private List<Order> recentOrders;
}

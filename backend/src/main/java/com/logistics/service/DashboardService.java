package com.logistics.service;

import com.logistics.dto.DashboardVO;
import com.logistics.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final WarehouseRepository warehouseRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;

    public DashboardVO overview() {
        DashboardVO vo = new DashboardVO();

        vo.setTotalOrders(orderRepository.count());
        vo.setPendingOrders(orderRepository.countByStatus("PENDING"));
        vo.setPickedUpOrders(orderRepository.countByStatus("PICKED_UP"));
        vo.setInTransitOrders(orderRepository.countByStatus("IN_TRANSIT"));
        vo.setDeliveringOrders(orderRepository.countByStatus("DELIVERING"));
        vo.setDeliveredOrders(orderRepository.countByStatus("DELIVERED"));
        vo.setCancelledOrders(orderRepository.countByStatus("CANCELLED"));

        vo.setTotalWarehouses(warehouseRepository.count());
        vo.setActiveWarehouses(warehouseRepository.countByStatus("ACTIVE"));

        vo.setTotalVehicles(vehicleRepository.count());
        vo.setIdleVehicles(vehicleRepository.countByStatus("IDLE"));
        vo.setInTransitVehicles(vehicleRepository.countByStatus("IN_TRANSIT"));
        vo.setMaintenanceVehicles(vehicleRepository.countByStatus("MAINTENANCE"));

        vo.setTotalDrivers(driverRepository.count());
        vo.setAvailableDrivers(driverRepository.countByStatus("AVAILABLE"));
        vo.setBusyDrivers(driverRepository.countByStatus("BUSY"));
        vo.setRestDrivers(driverRepository.countByStatus("REST"));

        String[] orderStatuses = {"PENDING", "PICKED_UP", "IN_TRANSIT", "DELIVERING", "DELIVERED", "CANCELLED"};
        String[] orderStatusLabels = {"待处理", "已揽件", "运输中", "派送中", "已签收", "已取消"};
        List<Map<String, Object>> dist = new ArrayList<>();
        for (int i = 0; i < orderStatuses.length; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", orderStatusLabels[i]);
            item.put("value", orderRepository.countByStatus(orderStatuses[i]));
            dist.add(item);
        }
        vo.setStatusDistribution(dist);

        vo.setRecentOrders(new ArrayList<>(orderRepository.findAll(
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createTime"))
        ).getContent()));
        return vo;
    }
}

package com.logistics.controller;

import com.logistics.common.PageResult;
import com.logistics.common.Result;
import com.logistics.dto.OrderRequest;
import com.logistics.dto.StatusRequest;
import com.logistics.entity.Order;
import com.logistics.entity.TrackingEvent;
import com.logistics.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/page")
    public Result<PageResult<Order>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String status) {
        return Result.success(orderService.page(pageNum, pageSize, keyword, status));
    }

    @GetMapping("/{id}")
    public Result<Order> getById(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    @GetMapping("/{id}/tracking")
    public Result<List<TrackingEvent>> tracking(@PathVariable Long id) {
        return Result.success(orderService.getTracking(id));
    }

    @PostMapping
    public Result<Order> create(@RequestBody @Valid OrderRequest req) {
        return Result.success(orderService.create(req));
    }

    @PutMapping("/{id}")
    public Result<Order> update(@PathVariable Long id, @RequestBody @Valid OrderRequest req) {
        return Result.success(orderService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return Result.success();
    }

    @PatchMapping("/{id}/status")
    public Result<Order> updateStatus(@PathVariable Long id, @RequestBody StatusRequest req) {
        return Result.success(orderService.updateStatus(id, req));
    }
}

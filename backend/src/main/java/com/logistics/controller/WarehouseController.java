package com.logistics.controller;

import com.logistics.common.PageResult;
import com.logistics.common.Result;
import com.logistics.dto.WarehouseRequest;
import com.logistics.entity.Warehouse;
import com.logistics.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @GetMapping("/page")
    public Result<PageResult<Warehouse>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                              @RequestParam(required = false) String keyword) {
        return Result.success(warehouseService.page(pageNum, pageSize, keyword));
    }

    @GetMapping("/all")
    public Result<List<Warehouse>> all() {
        return Result.success(warehouseService.listAll());
    }

    @GetMapping("/{id}")
    public Result<Warehouse> getById(@PathVariable Long id) {
        return Result.success(warehouseService.getById(id));
    }

    @PostMapping
    public Result<Warehouse> create(@RequestBody @Valid WarehouseRequest req) {
        return Result.success(warehouseService.create(req));
    }

    @PutMapping("/{id}")
    public Result<Warehouse> update(@PathVariable Long id, @RequestBody @Valid WarehouseRequest req) {
        return Result.success(warehouseService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        warehouseService.delete(id);
        return Result.success();
    }
}

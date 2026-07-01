package com.logistics.controller;

import com.logistics.common.PageResult;
import com.logistics.common.Result;
import com.logistics.dto.VehicleRequest;
import com.logistics.entity.Vehicle;
import com.logistics.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping("/page")
    public Result<PageResult<Vehicle>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String status) {
        return Result.success(vehicleService.page(pageNum, pageSize, keyword, status));
    }

    @GetMapping("/all")
    public Result<List<Vehicle>> all() {
        return Result.success(vehicleService.listAll());
    }

    @GetMapping("/{id}")
    public Result<Vehicle> getById(@PathVariable Long id) {
        return Result.success(vehicleService.getById(id));
    }

    @PostMapping
    public Result<Vehicle> create(@RequestBody @Valid VehicleRequest req) {
        return Result.success(vehicleService.create(req));
    }

    @PutMapping("/{id}")
    public Result<Vehicle> update(@PathVariable Long id, @RequestBody @Valid VehicleRequest req) {
        return Result.success(vehicleService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return Result.success();
    }
}
